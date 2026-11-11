package ir.ac.sharif.selab.config;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.domain.Assignment;
import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.Enrollment;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.domain.Submission;
import ir.ac.sharif.selab.repository.AppUserRepository;
import ir.ac.sharif.selab.repository.AssignmentRepository;
import ir.ac.sharif.selab.repository.CourseRepository;
import ir.ac.sharif.selab.repository.EnrollmentRepository;
import ir.ac.sharif.selab.repository.SubmissionRepository;
import ir.ac.sharif.selab.service.AnnouncementService;
import ir.ac.sharif.selab.web.dto.CreateAnnouncementRequest;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Component
public class DemoDataSeeder implements CommandLineRunner {

    private final AppUserRepository users;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final AnnouncementService announcements;

    public DemoDataSeeder(AppUserRepository users,
                          CourseRepository courses,
                          EnrollmentRepository enrollments,
                          AssignmentRepository assignments,
                          SubmissionRepository submissions,
                          AnnouncementService announcements) {
        this.users = users;
        this.courses = courses;
        this.enrollments = enrollments;
        this.assignments = assignments;
        this.submissions = submissions;
        this.announcements = announcements;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) {
            return;
        }

        AppUser instructorRezaei = users.save(new AppUser("دکتر رضایی", Role.INSTRUCTOR));
        AppUser instructorMohammadi = users.save(new AppUser("دکتر محمدی", Role.INSTRUCTOR));
        AppUser sara = users.save(new AppUser("سارا احمدی", Role.STUDENT));
        AppUser ali = users.save(new AppUser("علی کریمی", Role.STUDENT));
        AppUser maryam = users.save(new AppUser("مریم حسینی", Role.STUDENT));
        AppUser reza = users.save(new AppUser("رضا نوری", Role.STUDENT));

        Course programming = courses.save(new Course("CS101", "مبانی برنامه‌نویسی", instructorRezaei));
        programming.publish();
        Course dataStructures = courses.save(new Course("CS201", "ساختمان داده‌ها", instructorRezaei));
        dataStructures.publish();
        Course databases = courses.save(new Course("CS301", "پایگاه داده", instructorMohammadi));
        databases.publish();
        Course softwareEngineering = courses.save(new Course("CS401", "مهندسی نرم‌افزار", instructorMohammadi));
        Course artificialIntelligence = courses.save(new Course("CS501", "هوش مصنوعی", instructorRezaei));

        Instant now = Instant.now();
        enroll(programming, sara);
        enroll(programming, ali);
        enroll(programming, maryam);
        enroll(dataStructures, sara);
        enroll(dataStructures, reza);
        enroll(databases, ali);
        enroll(databases, reza);

        Assignment programmingOne = assignments.save(new Assignment(
                programming,
                "تمرین ۱: متغیرها و انواع داده",
                "پاسخ خود را درباره تفاوت انواع داده بنویسید.",
                now.plus(Duration.ofDays(5))));
        programmingOne.publish();
        Assignment programmingTwo = assignments.save(new Assignment(
                programming,
                "تمرین ۲: حلقه‌ها",
                "یک برنامه کوتاه با حلقه بنویسید و نشانی آن را ارسال کنید.",
                now.plus(Duration.ofDays(12))));
        programmingTwo.publish();
        Assignment structuresOne = assignments.save(new Assignment(
                dataStructures,
                "تمرین ۱: آرایه‌ها",
                "پیچیدگی زمانی دسترسی به آرایه را توضیح دهید.",
                now.plus(Duration.ofDays(7))));
        structuresOne.publish();
        Assignment structuresTwo = assignments.save(new Assignment(
                dataStructures,
                "تمرین ۲: پشته",
                "پیاده‌سازی پشته با آرایه را توضیح دهید.",
                now.plus(Duration.ofDays(14))));
        structuresTwo.publish();
        Assignment databasesOne = assignments.save(new Assignment(
                databases,
                "تمرین ۱: طراحی جدول",
                "طرح جدول‌های یک کتابخانه کوچک را بنویسید.",
                now.plus(Duration.ofDays(6))));
        databasesOne.publish();
        Assignment databasesTwo = assignments.save(new Assignment(
                databases,
                "تمرین ۲: نرمال‌سازی",
                "جدول‌های تمرین اول را تا فرم نرمال سوم ببرید.",
                now.plus(Duration.ofDays(10))));
        databasesTwo.publish();
        assignments.save(new Assignment(
                softwareEngineering,
                "تمرین ۱: نمودار کلاس",
                "نمودار کلاس یک سامانه خرید را طراحی کنید.",
                now.plus(Duration.ofDays(9))));
        assignments.save(new Assignment(
                artificialIntelligence,
                "تمرین ۱: جست‌وجوی هوشمند",
                "الگوریتم جست‌وجوی A* را توضیح دهید.",
                now.plus(Duration.ofDays(11))));

        Submission saraProgrammingOne = new Submission(
                programmingOne, sara,
                "متغیرها ظرف نگهداری داده هستند و نوع آن‌ها مشخص می‌کند چه عملیاتی مجاز است.",
                null);
        saraProgrammingOne.review(18, "پاسخ کامل و دقیق بود.", now);
        submissions.save(saraProgrammingOne);

        submissions.save(new Submission(
                programmingTwo, sara,
                null,
                "https://example.com/homeworks/loops"));

        Submission maryamProgrammingOne = new Submission(
                programmingOne, maryam,
                "متغیرها برای ذخیره مقادیر استفاده می‌شوند.",
                null);
        maryamProgrammingOne.review(15, "خوب بود، اما توضیح انواع داده ناقص است.", now);
        submissions.save(maryamProgrammingOne);

        submissions.save(new Submission(
                structuresOne, ali,
                "دسترسی به آرایه از مرتبه O(1) است.",
                null));

        Submission aliDatabasesOne = new Submission(
                databasesOne, ali,
                "جدول‌های کتاب، عضو و امانت را در نظر گرفتم.",
                null);
        aliDatabasesOne.review(12, "طراحی نیاز به بازبینی دارد.", now);
        submissions.save(aliDatabasesOne);

        submissions.save(new Submission(
                structuresOne, reza,
                null,
                "https://example.com/homeworks/arrays"));

        announcements.publish(programming.getId(), instructorRezaei.getId(),
                new CreateAnnouncementRequest("شروع کلاس", "کلاس‌های این درس از هفته آینده برگزار می‌شود."));
        announcements.publish(databases.getId(), instructorMohammadi.getId(),
                new CreateAnnouncementRequest("تغییر ساعت کلاس", "ساعت کلاس این هفته تغییر کرده است."));
    }

    private void enroll(Course course, AppUser student) {
        enrollments.save(new Enrollment(course, student, Instant.now()));
    }
}
