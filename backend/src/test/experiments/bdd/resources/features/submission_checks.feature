Feature: Submission checks

  Background:
    Given a published course with an enrolled student and a published assignment
    And the instructor has already graded a submission with 14 and feedback "قابل قبول"

  Scenario: Submitting through the answer box
    Given I am on the assignment page
    When I paste "پاسخ من" into the answer box
    And I press the submit button
    Then I should see the message "پاسخ با موفقیت ثبت شد"

  Scenario: Student submits and instructor grades in one go
    When the student submits a text answer and the instructor grades it with 15 and feedback "خوب"
    Then the submission has grade 15
    And the submission has feedback "خوب"
    And the report shows a submission

  Scenario: Successful request
    When the student posts a text answer
    Then the request is successful

  Scenario: Report counts after grading
    When the instructor opens the report
    Then the course report shows one graded submission

  Scenario: Submission via endpoint
    When I post to "/api/assignments/{id}/submissions" with JSON field "content"
    Then the response contains the created submission
