package com.recruitspeakers.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.http.MediaType;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;

@ActiveProfiles("test")
@SpringBootTest(properties="spring.config.import=")
@AutoConfigureMockMvc
@Transactional
class ContractIntegrationTests {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;
    @Autowired PasswordEncoder encoder;
    long reviewer, speakerUser, speaker;

    @BeforeEach void seed() {
        db.update("DELETE FROM match_candidates"); db.update("DELETE FROM media"); db.update("DELETE FROM nps_ratings");
        db.update("DELETE FROM evaluations"); db.update("DELETE FROM performances"); db.update("DELETE FROM speaker_topics");
        db.update("DELETE FROM talks"); db.update("DELETE FROM conferences"); db.update("DELETE FROM speakers"); db.update("DELETE FROM users");
        reviewer=user("Reviewer","DEVREL");speakerUser=user("Иван Петров","SPEAKER");
        // Deliberately different profile/user IDs; prevents accidental reliance on equal sequences.
        speaker=50000+speakerUser;
        db.update("INSERT INTO speakers(id,user_id,city,position) VALUES(?,?,?,?)",speaker,speakerUser,"Москва","Developer");
        db.update("INSERT INTO speaker_topics(speaker_id,topic) VALUES(?,?)",speaker,"Backend");
    }
    long user(String name,String role) {
        String email="user"+System.nanoTime()+"@example.com";
        db.update("INSERT INTO users(name,email,role,password_hash) VALUES(?,?,?,?)",name,email,role,encoder.encode("test-password"));
        return db.queryForObject("SELECT id FROM users WHERE email=?",Long.class,email);
    }
    MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder r,String role,long id) {
        return r.with(jwt().jwt(j->j.subject(Long.toString(id)).claim("role",role)).authorities(new SimpleGrantedAuthority("ROLE_"+role)));
    }
    MockHttpServletRequestBuilder dev(MockHttpServletRequestBuilder r) {return auth(r,"DEVREL",reviewer);}
    String bot() {return """
        {"full_name":"Иван Петров","title":"HighLoad++","event_date":"2026-06-15","city":"Москва","venue_type":"external","source_url":null,"reported_by_self":false,"source":"bot"}
        """;}
    long create(String body) throws Exception {
        mvc.perform(dev(post("/api/performances")).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        return db.queryForObject("SELECT MAX(id) FROM performances",Long.class);
    }
    void confirm(long id) throws Exception {
        mvc.perform(dev(patch("/api/performances/"+id+"/verify")).contentType(MediaType.APPLICATION_JSON).content("{\"action\":\"confirm\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id)).andExpect(jsonPath("$.status").value("verified"));
    }
    String token(long id) {return db.queryForObject("SELECT qr_token FROM performances WHERE id=?",String.class,id);}

    @Test void botContractAndCanonicalSpeakerId() throws Exception {
        long id=create(bot());
        assertEquals("pending_verification",db.queryForObject("SELECT status FROM performances WHERE id=?",String.class,id));
        assertNull(db.queryForObject("SELECT speaker_id FROM performances WHERE id=?",Long.class,id));
        confirm(id);
        assertEquals(speakerUser,db.queryForObject("SELECT speaker_id FROM performances WHERE id=?",Long.class,id));
        mvc.perform(dev(get("/api/performances/"+id))).andExpect(jsonPath("$.speaker_id").value(speaker));
    }
    @Test void parserAcceptsUnknownDateAndDoesNotAutoAttach() throws Exception {
        long id=create("{\"full_name_hint\":\"Иван Петров\",\"title\":\"Доклад\",\"event_date\":null,\"source_url\":\"https://example.com/talk\",\"source\":\"parser\"}");
        assertNull(db.queryForObject("SELECT speaker_id FROM performances WHERE id=?",Long.class,id));
        mvc.perform(dev(get("/api/verification-queue"))).andExpect(jsonPath("$[0].status").value("parsed_unverified"))
            .andExpect(jsonPath("$[0].event_date").doesNotExist()).andExpect(jsonPath("$[0].match_score").value(1.0))
            .andExpect(jsonPath("$[0].candidates[0].speaker_id").value(speaker));
    }
    @Test void queueIncludesNoMatchRecords() throws Exception {
        long id=create(bot().replace("Иван Петров","Неизвестный спикер"));
        mvc.perform(dev(get("/api/verification-queue"))).andExpect(jsonPath("$[0].id").value(id)).andExpect(jsonPath("$[0].match_score").doesNotExist());
        mvc.perform(dev(patch("/api/performances/"+id+"/verify")).contentType(MediaType.APPLICATION_JSON).content("{\"action\":\"confirm\"}")).andExpect(status().isConflict());
    }
    @Test void selfReportNeedsNoMatchCandidate() throws Exception {
        long id=create(bot().replace("\"reported_by_self\":false","\"reported_by_self\":true"));
        assertEquals("self_reported",db.queryForObject("SELECT status FROM performances WHERE id=?",String.class,id));
        confirm(id);assertEquals(0,db.queryForObject("SELECT COUNT(*) FROM match_candidates",Integer.class));
    }
    @Test void speakerCannotImpersonateAnotherPerson() throws Exception {
        mvc.perform(auth(post("/api/performances"),"SPEAKER",speakerUser).contentType(MediaType.APPLICATION_JSON).content(bot())).andExpect(status().isBadRequest());
        String body=bot().replace("\"reported_by_self\":false","\"reported_by_self\":true").replace("Иван Петров","Другой человек");
        mvc.perform(auth(post("/api/performances"),"SPEAKER",speakerUser).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk()).andExpect(jsonPath("$.full_name").value("Иван Петров")).andExpect(jsonPath("$.speaker_id").value(speaker));
    }
    @Test void rejectFinalizesWholePerformanceAndClosesCandidates() throws Exception {
        long id=create(bot());
        db.update("INSERT INTO match_candidates(performance_id,speaker_id,score,status) VALUES(?,?,100,'pending')",id,speakerUser);
        mvc.perform(dev(patch("/api/performances/"+id+"/verify")).contentType(MediaType.APPLICATION_JSON).content("{\"action\":\"reject\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("rejected"));
        assertEquals("rejected",db.queryForObject("SELECT status FROM match_candidates WHERE performance_id=?",String.class,id));
        mvc.perform(dev(get("/api/verification-queue"))).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(dev(patch("/api/performances/"+id+"/verify")).contentType(MediaType.APPLICATION_JSON).content("{\"action\":\"confirm\"}")).andExpect(status().isConflict());
    }
    @Test void genericStatusEndpointCannotBypassIdentityVerification() throws Exception {
        long id=create(bot().replace("Иван Петров","Неизвестный"));
        mvc.perform(dev(patch("/performances/"+id+"/status")).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"verified\"}")).andExpect(status().isConflict());
    }
    @Test void repeatedConfirmationIsRejected() throws Exception {
        long id=create(bot());confirm(id);
        mvc.perform(dev(patch("/api/performances/"+id+"/verify")).contentType(MediaType.APPLICATION_JSON).content("{\"action\":\"confirm\"}")).andExpect(status().isConflict());
        mvc.perform(dev(post("/api/matching")).contentType(MediaType.APPLICATION_JSON).content("{\"performanceId\":"+id+",\"speakerName\":\"Иван Петров\"}")).andExpect(status().isConflict());
    }
    @Test void ambiguousNameRequiresExplicitSelection() throws Exception {
        long second=user("Иван Петров","SPEAKER");db.update("INSERT INTO speakers(user_id) VALUES(?)",second);
        long id=create(bot());
        mvc.perform(dev(patch("/api/performances/"+id+"/verify")).contentType(MediaType.APPLICATION_JSON).content("{\"action\":\"confirm\"}")).andExpect(status().isConflict());
        mvc.perform(dev(patch("/api/performances/"+id+"/verify")).contentType(MediaType.APPLICATION_JSON).content("{\"action\":\"confirm\",\"speaker_id\":"+speaker+"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.speaker_id").value(speaker));
    }
    @Test void candidateMustBelongToPerformance() throws Exception {
        long a=create(bot()),b=create(bot());
        db.update("INSERT INTO match_candidates(performance_id,speaker_id,score,status) VALUES(?,?,90,'pending')",a,speakerUser);
        long candidate=db.queryForObject("SELECT id FROM match_candidates WHERE performance_id=?",Long.class,a);
        mvc.perform(dev(patch("/api/performances/"+b+"/verify")).contentType(MediaType.APPLICATION_JSON).content("{\"action\":\"confirm\",\"match_candidate_id\":"+candidate+"}")).andExpect(status().isBadRequest());
    }
    @Test void selectedCandidateConfirmedOthersRejected() throws Exception {
        long other=user("Иван Петрович","SPEAKER");db.update("INSERT INTO speakers(user_id) VALUES(?)",other);
        long id=create(bot());
        db.update("INSERT INTO match_candidates(performance_id,speaker_id,score,status) VALUES(?,?,90,'pending'),(?,?,86,'pending')",id,speakerUser,id,other);
        long candidate=db.queryForObject("SELECT id FROM match_candidates WHERE performance_id=? AND speaker_id=?",Long.class,id,speakerUser);
        mvc.perform(dev(patch("/api/performances/"+id+"/verify")).contentType(MediaType.APPLICATION_JSON).content("{\"action\":\"confirm\",\"match_candidate_id\":"+candidate+"}")).andExpect(status().isOk());
        assertEquals("confirmed",db.queryForObject("SELECT status FROM match_candidates WHERE id=?",String.class,candidate));
        assertEquals("rejected",db.queryForObject("SELECT status FROM match_candidates WHERE speaker_id=?",String.class,other));
    }
    @Test void anonymousQrAndNpsContract() throws Exception {
        long id=create(bot());
        mvc.perform(get("/api/performances/by-token/"+token(id))).andExpect(status().isNotFound());
        confirm(id);
        mvc.perform(get("/api/performances/by-token/"+token(id))).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id)).andExpect(jsonPath("$.speaker_full_name").value("Иван Петров"));
        mvc.perform(post("/api/nps").contentType(MediaType.APPLICATION_JSON).content("{\"performance_id\":"+id+",\"score\":9,\"comment\":null}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").isNumber());
        assertEquals(9,db.queryForObject("SELECT score FROM nps_ratings WHERE performance_id=?",Integer.class,id));
        mvc.perform(get("/api/performances/by-token/unknown")).andExpect(status().isNotFound());
    }
    @Test void qrPngContainsPerformanceUrl() throws Exception {
        long id=create(bot());confirm(id);
        byte[] bytes=mvc.perform(dev(get("/api/performances/"+id+"/qr"))).andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG)).andReturn().getResponse().getContentAsByteArray();
        var img=javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(bytes));
        var bitmap=new com.google.zxing.BinaryBitmap(new com.google.zxing.common.HybridBinarizer(new com.google.zxing.client.j2se.BufferedImageLuminanceSource(img)));
        assertEquals("http://localhost:8080/nps.html?token="+token(id),new com.google.zxing.MultiFormatReader().decode(bitmap).getText());
    }
    @Test void npsValidation() throws Exception {
        long id=create(bot());confirm(id);
        for(int score:new int[]{-1,11})mvc.perform(post("/api/nps").contentType(MediaType.APPLICATION_JSON).content("{\"performance_id\":"+id+",\"score\":"+score+"}")).andExpect(status().isBadRequest());
    }
    @Test void editingSupportsNullAndRejectsInvalidDate() throws Exception {
        long id=create(bot());
        mvc.perform(dev(patch("/api/performances/"+id)).contentType(MediaType.APPLICATION_JSON).content("{\"city\":\"Казань\",\"event_date\":null}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.city").value("Казань")).andExpect(jsonPath("$.event_date").doesNotExist());
        mvc.perform(dev(patch("/api/performances/"+id)).contentType(MediaType.APPLICATION_JSON).content("{\"event_date\":\"2026-13-45\"}")).andExpect(status().isBadRequest());
        mvc.perform(dev(patch("/api/performances/"+id)).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"verified\"}")).andExpect(status().isBadRequest());
    }
    @Test void corsPreflightAndReviewerRole() throws Exception {
        mvc.perform(options("/api/performances").header("Origin","http://localhost:5173").header("Access-Control-Request-Method","POST").header("Access-Control-Request-Headers","authorization,content-type"))
            .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin","http://localhost:5173"));
        mvc.perform(auth(get("/api/verification-queue"),"SPEAKER",speakerUser)).andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/verification-queue"),"COMMUNICATOR",speakerUser)).andExpect(status().isForbidden());
    }
    @Test void realLoginIssuesUsableToken() throws Exception {
        String email=db.queryForObject("SELECT email FROM users WHERE id=?",String.class,reviewer);
        String body=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\""+email+"\",\"password\":\"test-password\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token=com.jayway.jsonpath.JsonPath.read(body,"$.token");
        mvc.perform(get("/api/auth/me").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("DEVREL"));
        mvc.perform(get("/api/verification-queue").header("Authorization","Bearer "+token)).andExpect(status().isOk());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\""+email+"\",\"password\":\"wrong\"}")).andExpect(status().isUnauthorized());
    }
    @Test void registrationCannotSetPrivilegesOrComputedPromotion() throws Exception {
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"New\",\"email\":\"new@example.com\",\"password\":\"password\",\"role\":\"ADMIN\",\"promotionCandidate\":true,\"nps\":10}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("SPEAKER")).andExpect(jsonPath("$.passwordHash").doesNotExist());
        assertFalse(db.queryForObject("SELECT s.promotion_candidate FROM speakers s JOIN users u ON u.id=s.user_id WHERE u.email='new@example.com'",Boolean.class));
    }
    @Test void dashboardUsesOnlyVerifiedDataAndIncludesZeroBlindSpots() throws Exception {
        mvc.perform(dev(get("/api/dashboard/blind-spots"))).andExpect(status().isOk()).andExpect(jsonPath("$[0].performancesCount").value(0));
        long id=create(bot());confirm(id);long pending=create(bot());
        db.update("UPDATE performances SET speaker_id=? WHERE id=?",speakerUser,pending);
        db.update("INSERT INTO evaluations(performance_id,evaluator_id,score_structure,score_expertise,score_delivery,score_audience,score_materials,recommend) VALUES(?,?,4,4,4,4,4,TRUE),(?,?,1,1,1,1,1,FALSE)",id,reviewer,pending,reviewer);
        db.update("INSERT INTO nps_ratings(performance_id,score) VALUES(?,10),(?,0)",id,pending);
        mvc.perform(dev(get("/api/dashboard/rating?city=Москва&topic=Backend"))).andExpect(status().isOk()).andExpect(jsonPath("$[0].speakerId").value(speaker))
            .andExpect(jsonPath("$[0].performancesCount").value(1)).andExpect(jsonPath("$[0].overallRating").value(9.0));
        mvc.perform(dev(get("/api/dashboard/candidates"))).andExpect(jsonPath("$[0].potential").value(true));
        mvc.perform(dev(get("/api/speakers/"+speaker))).andExpect(jsonPath("$.userId").value(speakerUser)).andExpect(jsonPath("$.externalTalksCount").value(1)).andExpect(jsonPath("$.topics[0]").value("Backend"));
    }
    @Test void unverifiedRecommendationCannotPromoteSpeaker() throws Exception {
        long id=create(bot());db.update("UPDATE performances SET speaker_id=? WHERE id=?",speakerUser,id);
        db.update("INSERT INTO evaluations(performance_id,evaluator_id,score_structure,score_expertise,score_delivery,score_audience,score_materials,recommend) VALUES(?,?,5,5,5,5,5,TRUE)",id,reviewer);
        mvc.perform(dev(get("/api/dashboard/candidates"))).andExpect(jsonPath("$.length()").value(0));
    }
    @Test void evaluationValidationAndAuthorFromJwt() throws Exception {
        long id=create(bot());confirm(id);
        String body="{\"performanceId\":"+id+",\"scoreStructure\":5,\"scoreExpertise\":5,\"scoreDelivery\":5,\"scoreAudience\":5,\"scoreMaterials\":5,\"recommend\":true,\"comment\":null}";
        mvc.perform(dev(post("/api/evaluations")).contentType(MediaType.APPLICATION_JSON).content(body.replace("\"scoreStructure\":5","\"scoreStructure\":6"))).andExpect(status().isBadRequest());
        mvc.perform(dev(post("/api/evaluations")).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andExpect(jsonPath("$.evaluatorId").value(reviewer));
        mvc.perform(dev(post("/api/evaluations")).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
    }
    @Test void mediaSearchAndCsvUseRealData() throws Exception {
        long id=create(bot());confirm(id);
        db.update("INSERT INTO media(performance_id,media_type,url,title) VALUES(?,'slides','https://example.com/slides','Java Spring')",id);
        mvc.perform(dev(get("/api/media?q=spring&mediaType=slides"))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(dev(get("/api/media?q=python"))).andExpect(jsonPath("$.length()").value(0));
        String csv=mvc.perform(dev(get("/api/export/speakers.csv"))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(csv.contains("Иван Петров"));assertTrue(csv.contains("Backend"));assertTrue(csv.contains("\""+speaker+"\""));
    }
}
