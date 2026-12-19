
interface Task {
    void displayTaskDetails();
}

class AssignmentTask implements Task {

    private String title;
    private String dueDate;

    public AssignmentTask(String title, String dueDate) {
        this.title = title;
        this.dueDate = dueDate;
    }

    @Override
    public void displayTaskDetails() {
        System.out.println("Task Type: Assignment");
        System.out.println("Title: " + title);
        System.out.println("Due Date: " + dueDate);
        System.out.println("-------------------------");
    }
}

class ExamTask implements Task {

    private String subject;
    private String examDate;

    public ExamTask(String subject, String examDate) {
        this.subject = subject;
        this.examDate = examDate;
    }

    @Override
    public void displayTaskDetails() {
        System.out.println("Task Type: Examination");
        System.out.println("Subject: " + subject);
        System.out.println("Exam Date: " + examDate);
        System.out.println("-------------------------");
    }
}

public class TaskManagerOOP {

    public static void main(String[] args) {

        Task assignment = new AssignmentTask(
                "Java Programming Project", "December 24, 2026");

        Task exam = new ExamTask(
                "Digital Electronics", "December 28, 2026");

        System.out.println("STUDENT TASK DETAILS");
        System.out.println("=========================");

        assignment.displayTaskDetails();
        exam.displayTaskDetails();
    }
}