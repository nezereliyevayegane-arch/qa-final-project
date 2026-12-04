@api
Feature: Exam Creation API
  Müəllimin sual bankından və random suallarla imtahan yaratması

  Background:
    Given Define exam request
    And Add exam base url "https://test.parabola.az/parabola"
    And Add exam header "Authorization" = "Bearer token"
    And Add exam header "Content-Type" = "application/json"

  # POST /exams/from-bank

  Scenario: TC-142 - Sual bankından uğurla imtahan yaradılması
    Given Add exam endpoint "/exams/from-bank"
    And Add exam request body from file "TC142_create_exam_from_bank.json"
    When Send exam "POST" method
    Then Check exam status is 201
    And Check created exam response contains ID

  Scenario: TC-146 - Başqa müəllimə aid suallarla imtahan yaradılmasının bloklanması
    Given Add exam endpoint "/exams/from-bank"
    And Add exam request body from file "TC146_question_from_another_teacher.json"
    When Send exam "POST" method
    Then Check exam status is 403
    And Check access denied error response

  Scenario: TC-147 - Boş questionIds array ilə imtahan yaradılmasının bloklanması
    Given Add exam endpoint "/exams/from-bank"
    And Add exam request body from file "TC147_empty_question_ids.json"
    When Send exam "POST" method
    Then Check exam status is 400
    And Check exam validation response is not empty

  Scenario: TC-150 - GENERAL tipli imtahanın yaradılması və GET ilə yoxlanılması
    Given Add exam endpoint "/exams/from-bank"
    And Add exam request body from file "TC150_create_general_exam.json"
    When Send exam "POST" method
    Then Check exam status is 201
    And Save created exam ID

    Given Define exam request
    And Add exam base url "https://test.parabola.az/parabola"
    And Add exam header "Authorization" = "Bearer token"
    And Add exam header "Content-Type" = "application/json"
    And Add exam endpoint "/exams/{examId}"
    And Set saved exam ID
    When Send exam "GET" method
    Then Check exam status is 200
    And Check returned exam ID matches the requested ID
    And Check exam details are returned correctly

  Scenario: TC-151 - PRIVATE tipli imtahanın yaradılması və GET ilə yoxlanılması
    Given Add exam endpoint "/exams/from-bank"
    And Add exam request body from file "TC151_create_private_exam.json"
    When Send exam "POST" method
    Then Check exam status is 201
    And Save created exam ID

    Given Define exam request
    And Add exam base url "https://test.parabola.az/parabola"
    And Add exam header "Authorization" = "Bearer token"
    And Add exam header "Content-Type" = "application/json"
    And Add exam endpoint "/exams/{examId}"
    And Set saved exam ID
    When Send exam "GET" method
    Then Check exam status is 200
    And Check returned exam ID matches the requested ID
    And Check exam details are returned correctly

  Scenario: TC-152 - GROUP tipli imtahanın yaradılması və GET ilə yoxlanılması
    Given Add exam endpoint "/exams/from-bank"
    And Add exam request body from file "TC152_create_group_exam.json"
    When Send exam "POST" method
    Then Check exam status is 201
    And Save created exam ID

    Given Define exam request
    And Add exam base url "https://test.parabola.az/parabola"
    And Add exam header "Authorization" = "Bearer token"
    And Add exam header "Content-Type" = "application/json"
    And Add exam endpoint "/exams/{examId}"
    And Set saved exam ID
    When Send exam "GET" method
    Then Check exam status is 200
    And Check returned exam ID matches the requested ID
    And Check exam details are returned correctly

  Scenario: TC-156 - GROUP tipli imtahanın qrup seçilmədən yaradılmasının bloklanması
    Given Add exam endpoint "/exams/from-bank"
    And Add exam request body from file "TC156_group_exam_without_group.json"
    When Send exam "POST" method
    Then Check exam status is 400
    And Check exam validation response is not empty

  # POST /exams/from-bank/random

  Scenario: TC-159 - Random suallarla GENERAL tipli imtahanın yaradılması və GET ilə yoxlanılması
    Given Add exam endpoint "/exams/from-bank/random"
    And Add exam request body from file "TC159_random_general_exam.json"
    When Send exam "POST" method
    Then Check exam status is 201
    And Save created exam ID

    Given Define exam request
    And Add exam base url "https://test.parabola.az/parabola"
    And Add exam header "Authorization" = "Bearer token"
    And Add exam header "Content-Type" = "application/json"
    And Add exam endpoint "/exams/{examId}"
    And Set saved exam ID
    When Send exam "GET" method
    Then Check exam status is 200
    And Check returned exam ID matches the requested ID
    And Check exam details are returned correctly

  Scenario: TC-160 - Random suallarla PRIVATE tipli imtahanın yaradılması və GET ilə yoxlanılması
    Given Add exam endpoint "/exams/from-bank/random"
    And Add exam request body from file "TC160_random_private_exam.json"
    When Send exam "POST" method
    Then Check exam status is 201
    And Save created exam ID

    Given Define exam request
    And Add exam base url "https://test.parabola.az/parabola"
    And Add exam header "Authorization" = "Bearer token"
    And Add exam header "Content-Type" = "application/json"
    And Add exam endpoint "/exams/{examId}"
    And Set saved exam ID
    When Send exam "GET" method
    Then Check exam status is 200
    And Check returned exam ID matches the requested ID
    And Check exam details are returned correctly

  Scenario: TC-161 - Random suallarla GROUP tipli imtahanın yaradılması və GET ilə yoxlanılması
    Given Add exam endpoint "/exams/from-bank/random"
    And Add exam request body from file "TC161_random_group_exam.json"
    When Send exam "POST" method
    Then Check exam status is 201
    And Save created exam ID

    Given Define exam request
    And Add exam base url "https://test.parabola.az/parabola"
    And Add exam header "Authorization" = "Bearer token"
    And Add exam header "Content-Type" = "application/json"
    And Add exam endpoint "/exams/{examId}"
    And Set saved exam ID
    When Send exam "GET" method
    Then Check exam status is 200
    And Check returned exam ID matches the requested ID
    And Check exam details are returned correctly

  Scenario: TC-162 - Sual bankında mövcud olandan artıq sayda random sual tələb edilməsi
    Given Add exam endpoint "/exams/from-bank/random"
    And Add exam request body from file "TC162_random_count_exceeds_bank.json"
    When Send exam "POST" method
    Then Check exam status is 400
    And Check exam validation response is not empty

  Scenario: TC-174 - Random sual sayının 0 göndərilməsi
    Given Add exam endpoint "/exams/from-bank/random"
    And Add exam request body from file "TC174_random_count_zero.json"
    When Send exam "POST" method
    Then Check exam status is 400
    And Check exam validation response is not empty

  Scenario: TC-184 - Dəstəklənməyən examType ilə random imtahan yaradılmasının bloklanması
    Given Add exam endpoint "/exams/from-bank/random"
    And Add exam request body from file "TC184_random_invalid_exam_type.json"
    When Send exam "POST" method
    Then Check exam status is 400
    And Check exam validation response is not empty
