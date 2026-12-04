@api
Feature: Parabola Exam Management API

  Background:
    Given Define exam request
    And Add exam base url "https://test.parabola.az/parabola"
    And Add exam header "Authorization" = "Bearer token"
    And Add exam header "Content-Type" = "application/json"


  Scenario: TC-97 - İmtahan siyahısının uğurla əldə edilməsi
    And Add exam endpoint "/exams"
    When Send exam "GET" method
    Then Check exam status is 200
    And Check exam response is not empty
    And Check exam list fields and data types


  Scenario: TC-100 - Başqa müəllimə aid imtahan məlumatlarının əldə edilməsinin məhdudlaşdırılması
    And Add exam endpoint "/exams/{examId}"
    And Set an exam ID "1" belonging to another teacher
    When Send exam "GET" method
    Then Check exam status is 403
    And Check access denied error response


  Scenario: TC-101 - Mövcud ID ilə imtahan məlumatlarının əldə edilməsi
    And Add exam endpoint "/exams/{examId}"
    And Set exam ID "29"
    When Send exam "GET" method
    Then Check exam status is 200
    And Check returned exam ID matches the requested ID
    And Check exam details are returned correctly


  Scenario: TC-102 - Mövcud olmayan ID ilə imtahan məlumatlarının əldə edilməməsi
    And Add exam endpoint "/exams/{examId}"
    And Set exam ID "999999999"
    When Send exam "GET" method
    Then Check exam status is 404
    And Check exam not found error response

  @ignore
  Scenario: Yanlış formatlı ID ilə imtahan məlumatlarının əldə edilməməsi
  Scenario: TC-103 - Yanlış formatlı ID ilə imtahan məlumatlarının əldə edilməməsi
    And Add exam endpoint "/exams/{examId}"
    And Set exam ID "abc123"
    When Send exam "GET" method
    Then Check exam status is 400
    And Check invalid exam ID validation response


  Scenario: TC-135 - Mövcud imtahanın uğurla clone edilməsi
    And Add exam endpoint "/exams/{examId}/clone"
    And Set exam ID "29"
    And Add exam request body from file "cloneExam.json"
    When Send exam "POST" method
    Then Check exam status is 201
    And Check cloned exam response is returned


  Scenario: TC-136 - Mövcud olmayan examId ilə clone əməliyyatının yoxlanılması
    And Add exam endpoint "/exams/{examId}/clone"
    And Set exam ID "99999999"
    And Add exam request body from file "cloneExam.json"
    When Send exam "POST" method
    Then Check exam status is 404


  Scenario: TC-137 - Başqa müəllimə məxsus imtahanın clone edilməsinin məhdudlaşdırılması
    And Add exam endpoint "/exams/{examId}/clone"
    And Set exam ID "1"
    And Add exam request body from file "cloneExam.json"
    When Send exam "POST" method
    Then Check exam status is 403

  @ignore
  Scenario: TC-138 - Yanlış formatlı examId ilə clone sorğusunun yoxlanılması
    And Add exam endpoint "/exams/{examId}/clone"
    And Set exam ID "abc123"
    And Add exam request body from file "cloneExam.json"
    When Send exam "POST" method
    Then Check exam status is 400

  @ignore
  Scenario: TC-129 - Mövcud imtahanın uğurla silinməsi
    And Add exam endpoint "/teacher/exams/{examId}"
    And Set exam ID "117"
    When Send exam "DELETE" method
    Then Check exam status is 204

    Given Define exam request
    And Add exam base url "https://test.parabola.az/parabola"
    And Add exam header "Authorization" = "Bearer token"
    And Add exam endpoint "/exams/{examId}"
    And Set exam ID "114"
    When Send exam "GET" method
    Then Check exam status is 404


  Scenario: TC-130 - Mövcud olmayan examId ilə delete sorğusunun yoxlanılması
    And Add exam endpoint "/teacher/exams/{examId}"
    And Set exam ID "9999"
    When Send exam "DELETE" method
    Then Check exam status is 404
    And Check exam not found error response


  Scenario: TC-132 - Başqa müəllimə məxsus imtahanın silinməsinin yoxlanılması
    And Add exam endpoint "/teacher/exams/{examId}"
    And Set exam ID "1"
    When Send exam "DELETE" method
    Then Check exam status is 403
    And Check access denied error response
