import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;

public class TimetableTest {

    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        Timetable timetable = new Timetable();
        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        timetable.addNewTrainingSession(singleTrainingSession);

        List<TrainingSession> mondaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        assertEquals(1, mondaySessions.size());
        assertEquals(singleTrainingSession, mondaySessions.getFirst());

        List<TrainingSession> tuesdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        assertTrue(tuesdaySessions.isEmpty());
    }

    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        Timetable timetable = new Timetable();
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);
        TrainingSession thursdayAdultTrainingSession = new TrainingSession(groupAdult, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(20, 0));
        timetable.addNewTrainingSession(thursdayAdultTrainingSession);

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        TrainingSession mondayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession thursdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(13, 0));
        TrainingSession saturdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.SATURDAY, new TimeOfDay(10, 0));


        timetable.addNewTrainingSession(mondayChildTrainingSession);
        timetable.addNewTrainingSession(thursdayChildTrainingSession);
        timetable.addNewTrainingSession(saturdayChildTrainingSession);

        // Понедельник: 1 занятие
        List<TrainingSession> mondaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        assertEquals(1, mondaySessions.size());

        // Четверг: 2 занятия (13:00 и 20:00)
        List<TrainingSession> thursdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY);
        assertEquals(2, thursdaySessions.size());
        assertEquals(thursdayChildTrainingSession, thursdaySessions.get(0)); // 13:00
        assertEquals(thursdayAdultTrainingSession, thursdaySessions.get(1)); // 20:00

        // Вторник: нет занятий
        List<TrainingSession> tuesdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        assertTrue(tuesdaySessions.isEmpty());
    }

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        // 1. Подготовка тестовых данных
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        TrainingSession singleTrainingSession = new TrainingSession(group, coach, DayOfWeek.MONDAY,
                new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        List<TrainingSession> foundAtCorrectTime = timetable.getTrainingSessionsForDayAndTime(
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));


        assertEquals(1, foundAtCorrectTime.size(),
                "Должна быть найдена 1 тренировка в понедельник в 13:00");
        assertEquals(singleTrainingSession, foundAtCorrectTime.getFirst(),
                "Найденная тренировка должна совпадать с добавленной");

        // 4. Проверка: отсутствие тренировки в другое время
        List<TrainingSession> foundAtWrongTime = timetable.getTrainingSessionsForDayAndTime(
                DayOfWeek.MONDAY, new TimeOfDay(14, 0));

        assertTrue(foundAtWrongTime.isEmpty(),
                "Не должно быть тренировок в понедельник в 14:00");
    }

    @Test
    void testGetCountByCoaches_EmptyTimetable() {
        Timetable timetable = new Timetable();
        List<CounterOfTrainings> result = timetable.getCountByCoaches();
        assertTrue(result.isEmpty(), "Для пустого расписания список должен быть пустым");
    }

    @Test
    void testGetCountByCoaches_SingleCoachMultipleTrainings() {
        Timetable timetable = new Timetable();
        Coach coach = new Coach("Иванов", "Иван", "Иванович");

        // Добавляем 3 тренировки одного тренера
        for (int i = 0; i < 3; i++) {
            timetable.addNewTrainingSession(new TrainingSession(
                    new Group("Группа " + i, Age.CHILD, 60),
                    coach, DayOfWeek.MONDAY, new TimeOfDay(10 + i, 0)
            ));
        }

        List<CounterOfTrainings> result = timetable.getCountByCoaches();

        assertEquals(1, result.size(), "Должен быть 1 тренер");
        assertEquals(coach, result.getFirst().getCoach(), "Тренер должен совпадать");
        assertEquals(3, result.getFirst().getCount(), "У тренера должно быть 3 тренировки");
    }

    @Test
    void testGetCountByCoaches_MultipleCoachesSortedByCount() {
        Timetable timetable = new Timetable();
        Coach coachA = new Coach("А", "А", "А");
        Coach coachB = new Coach("Б", "Б", "Б");
        Coach coachC = new Coach("В", "В", "В");

        // Тренер A: 4 тренировки
        for (int i = 0; i < 4; i++) {
            timetable.addNewTrainingSession(new TrainingSession(
                    new Group("A" + i, Age.ADULT, 90),
                    coachA, DayOfWeek.MONDAY, new TimeOfDay(9 + i, 0)
            ));
        }

        // Тренер B: 2 тренировки
        for (int i = 0; i < 2; i++) {
            timetable.addNewTrainingSession(new TrainingSession(
                    new Group("B" + i, Age.CHILD, 60),
                    coachB, DayOfWeek.TUESDAY, new TimeOfDay(10 + i, 0)
            ));
        }

        // Тренер C: 1 тренировка
        timetable.addNewTrainingSession(new TrainingSession(
                new Group("C0", Age.ADULT, 90),
                coachC, DayOfWeek.WEDNESDAY, new TimeOfDay(12, 0)
        ));

        List<CounterOfTrainings> result = timetable.getCountByCoaches();

        assertEquals(3, result.size(), "Должно быть 3 тренера");

        assertEquals(coachA, result.get(0).getCoach());
        assertEquals(4, result.get(0).getCount());
        assertEquals(coachB, result.get(1).getCoach());
        assertEquals(2, result.get(1).getCount());
        assertEquals(coachC, result.get(2).getCoach());
        assertEquals(1, result.get(2).getCount());
    }
}