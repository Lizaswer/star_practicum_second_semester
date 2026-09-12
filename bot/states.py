from aiogram.fsm.state import State, StatesGroup

class ReportForm(StatesGroup):
    choose_type = State()      
    full_name = State()
    event_name = State()
    event_date = State()
    city = State()
    venue_type = State()
    source_url = State()
    confirm = State()

class NpsForm(StatesGroup):    
    score = State()
    comment = State()
    
class VerifyForm(StatesGroup):
    reviewing = State()