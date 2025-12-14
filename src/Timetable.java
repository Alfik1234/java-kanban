import java.time.DayOfWeek;
import java.util.*;

public class Timetable {
    // Правильная структура: день → (время → список тренировок)
    private final Map<DayOfWeek, TreeMap<TimeOfDay, List<TrainingSession>>> timetable;

    public Timetable() {
        timetable = new HashMap<>();
        // Инициализируем все дни недели пустыми TreeMap
        for (DayOfWeek day : DayOfWeek.values()) {
            timetable.put(day, new TreeMap<>());
        }
    }

    public void addNewTrainingSession(TrainingSession trainingSession) {
        DayOfWeek day = trainingSession.getDayOfWeek();
        TimeOfDay time = trainingSession.getTimeOfDay();

        // Получаем TreeMap для этого дня
        TreeMap<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(day);

        // Если в это время ещё нет тренировок — создаём список
        if (!daySchedule.containsKey(time)) {
            daySchedule.put(time, new ArrayList<>());
        }

        // Добавляем тренировку в список
        daySchedule.get(time).add(trainingSession);
    }

    public List<TrainingSession> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        TreeMap<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(dayOfWeek);
        List<TrainingSession> result = new ArrayList<>();

        // Проходим по временам в отсортированном порядке
        for (TimeOfDay time : daySchedule.navigableKeySet()) {
            result.addAll(daySchedule.get(time));
        }
        return result;
    }

    public List<TrainingSession> getTrainingSessionsForDayAndTime(
            DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {

        TreeMap<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(dayOfWeek);

        // Если в это время нет тренировок — возвращаем пустой список
        if (!daySchedule.containsKey(timeOfDay)) {
            return new ArrayList<>();
        }

        return daySchedule.get(timeOfDay);
    }

    public List<CounterOfTrainings> getCountByCoaches() {
        Map<Coach, Integer> coachCount = new HashMap<>();


        for (TreeMap<TimeOfDay, List<TrainingSession>> daySchedule : timetable.values()) {
            for (List<TrainingSession> sessions : daySchedule.values()) {
                for (TrainingSession session : sessions) {
                    Coach coach = session.getCoach();
                    coachCount.merge(coach, 1, Integer::sum);  // вместо put(getOrDefault)
                }
            }
        }

        return coachCount.entrySet().stream()
                .map(entry -> new CounterOfTrainings(entry.getKey(), entry.getValue()))
                .sorted()  // использует compareTo() из CounterOfTrainings
                .toList();
    }
}
