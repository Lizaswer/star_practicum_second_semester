package com.recruitspeakers.app.service;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
@Service
public class ExportService {
    private final DashboardService dashboard;
    public ExportService(DashboardService dashboard) {this.dashboard=dashboard;}
    public byte[] exportSpeakersCsv() {
        StringBuilder b=new StringBuilder("\uFEFFspeakerId,userId,name,email,city,topics,externalTalksCount,nps,potential,rating\r\n");
        for(var s:dashboard.cards(null,null,null,null,null)) {
            Object[] cells={s.id(),s.userId(),s.name(),s.email(),s.city(),String.join("; ",s.topics()),s.externalTalksCount(),s.nps(),s.potential(),s.rating()};
            for(int i=0;i<cells.length;i++){if(i>0)b.append(',');b.append(csv(cells[i]));}b.append("\r\n");
        }
        return b.toString().getBytes(StandardCharsets.UTF_8);
    }
    private String csv(Object value) {
        String text=value==null?"":value.toString();
        if(text.stripLeading().matches("^[=+@-].*") || text.startsWith("\t") || text.startsWith("\r"))text="'"+text;
        return "\""+text.replace("\"","\"\"")+"\"";
    }
}
