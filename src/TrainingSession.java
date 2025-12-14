import java.time.DayOfWeek;


public class TrainingSession {
    private Group group;
    private Coach coach;
    private DayOfWeek dayOfWeek;
    private TimeOfDay timeOfDay;

    public TrainingSession(Group group, Coach coach, DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        this.group = group;
        this.coach = coach;
        this.dayOfWeek = dayOfWeek;
        this.timeOfDay = timeOfDay;
    }

    // Исправленный второй конструктор (Вариант 2)
    public TrainingSession(DayOfWeek day, TimeOfDay time, Group group, Coach coach) {
        this(group, coach, day, time);
    }

    public Group getGroup() { return group; }
    public Coach getCoach() { return coach; }
    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public TimeOfDay getTimeOfDay() { return timeOfDay; }

    @Override
    public String toString() {
        return String.format(
                ("День: %s, Время: %02d:%02d, Группа: %s, Тренер: %s %s %s"),
                dayOfWeek,
                timeOfDay.getHours(),
                timeOfDay.getMinutes(),
                group.getTitle(),
                coach.getSurname(),
                coach.getName(),
                coach.getMiddleName()
        );
    }
}
