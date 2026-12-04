@api
Feature: İmtahanın redaktə edilməsi (PUT /exams/{examId}/from-bank)

  Background:
    Given Define exam request
    And Add exam base url "https://test.parabola.az/parabola"
    And Add exam endpoint "/exams/{examId}/from-bank"
    And Add exam header "Authorization" = "Bearer token"
    And Add exam header "Content-Type" = "application/json"


  Scenario: TC-106 - Mövcud imtahanın uğurla redaktə edilməsi
    And Set exam ID "41"
    And Add exam request body from file "updateExam_TC106_TC107_TC111.json"
    When Send exam "PUT" method
    Then Check exam status is 200

  Scenario: TC-107 - Mövcud olmayan examId ilə imtahanın redaktə edilməsi
    And Set exam ID "999900"
    And Add exam request body from file "updateExam_TC106_TC107_TC111.json"
    When Send exam "PUT" method
    Then Check exam status is 404

  Scenario: TC-111 - Başqa müəllimə məxsus imtahanın redaktə edilməsi
    And Set exam ID "1"
    And Add exam request body from file "updateExam_TC106_TC107_TC111.json"
    When Send exam "PUT" method
    Then Check exam status is 403

  Scenario: TC-112 - Minimum müddət tələbinə uyğun olmayan dəyərlə redaktə
    And Set exam ID "34"
    And Add exam request body from file "updateExam_invalidDuration_TC112.json"
    When Send exam "PUT" method
    Then Check exam status is 400

  Scenario: TC-113 - Minimum bal tələbinə uyğun olmayan dəyərlə redaktə
    And Set exam ID "41"
    And Add exam request body from file "updateExam_invalidTotalMarks_TC113.json"
    When Send exam "PUT" method
    Then Check exam status is 400

  Scenario: TC-114 - Mövcud olmayan sual ID-si ilə imtahanın redaktə edilməsi
    And Set exam ID "33"
    And Add exam request body from file "updateExam_invalidQuestionId_TC114.json"
    When Send exam "PUT" method
    Then Check exam status is 404

  Scenario: TC-115 - Boş sual siyahısı ilə imtahanın redaktə edilməsi
    And Set exam ID "40"
    And Add exam request body from file "updateExam_emptyQuestionIds_TC115.json"
    When Send exam "PUT" method
    Then Check exam status is 400

  Scenario: TC-121 - Mövcud olmayan studentId ilə imtahanın redaktə edilməsi
    And Set exam ID "33"
    And Add exam request body from file "updateExam_invalidStudentId_TC121.json"
    When Send exam "PUT" method
    Then Check exam status is 404

  Scenario: TC-122 - Mövcud olmayan groupId ilə imtahanın redaktə edilməsi
    And Set exam ID "34"
    And Add exam request body from file "updateExam_invalidGroupId_TC122.json"
    When Send exam "PUT" method
    Then Check exam status is 404
