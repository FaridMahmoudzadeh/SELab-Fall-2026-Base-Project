package ir.ac.sharif.selab.regression;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.CourseStatus;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.web.BadRequestException;
import ir.ac.sharif.selab.web.ForbiddenException;
import ir.ac.sharif.selab.web.dto.AnnouncementDto;
import ir.ac.sharif.selab.web.dto.CreateAnnouncementRequest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnnouncementFanoutRegressionTest extends RegressionSupport {

    @Test
    void audienceSummaryListsEnrolledStudentsInNameOrder() {
        AppUser instructor = newUser(Role.INSTRUCTOR);
        Course course = newCourse(instructor, CourseStatus.PUBLISHED);
        AppUser first = users.save(new AppUser("الف دانشجو", Role.STUDENT));
        AppUser second = users.save(new AppUser("ب دانشجو", Role.STUDENT));
        enroll(course, second);
        enroll(course, first);

        AnnouncementDto announcement = announcementService.publish(
                course.getId(),
                instructor.getId(),
                new CreateAnnouncementRequest("عنوان اعلان", "متن اعلان"));

        assertThat(announcement.audienceCount()).isEqualTo(2);
        assertThat(announcement.audienceSummary()).isEqualTo("دانشجویان: الف دانشجو، ب دانشجو");
        assertThat(announcementService.list(course.getId(), instructor.getId())).hasSize(1);
    }

    @Test
    void emptyCourseUsesTheNoEnrollmentSummary() {
        AppUser instructor = newUser(Role.INSTRUCTOR);
        Course course = newCourse(instructor, CourseStatus.PUBLISHED);

        AnnouncementDto announcement = announcementService.publish(
                course.getId(),
                instructor.getId(),
                new CreateAnnouncementRequest("اعلان بدون دانشجو", "متن"));

        assertThat(announcement.audienceCount()).isZero();
        assertThat(announcement.audienceSummary()).isEqualTo("هیچ دانشجویی ثبت‌نام نکرده است");
    }

    @Test
    void anotherInstructorCannotPublish() {
        AppUser owner = newUser(Role.INSTRUCTOR);
        AppUser other = newUser(Role.INSTRUCTOR);
        Course course = newCourse(owner, CourseStatus.PUBLISHED);

        assertThatThrownBy(() -> announcementService.publish(
                course.getId(),
                other.getId(),
                new CreateAnnouncementRequest("عنوان", "متن")))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void draftCourseRejectsAnnouncements() {
        AppUser instructor = newUser(Role.INSTRUCTOR);
        Course course = newCourse(instructor, CourseStatus.DRAFT);

        assertThatThrownBy(() -> announcementService.publish(
                course.getId(),
                instructor.getId(),
                new CreateAnnouncementRequest("عنوان", "متن")))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void studentCannotPublishAnnouncements() {
        AppUser instructor = newUser(Role.INSTRUCTOR);
        AppUser student = newUser(Role.STUDENT);
        Course course = newCourse(instructor, CourseStatus.PUBLISHED);
        enroll(course, student);

        assertThatThrownBy(() -> announcementService.publish(
                course.getId(),
                student.getId(),
                new CreateAnnouncementRequest("عنوان", "متن")))
                .isInstanceOf(ForbiddenException.class);
    }
}
