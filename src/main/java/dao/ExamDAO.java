package dao;

import connection.DBConfig;
import entity.Exam;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class ExamDAO {

    public Exam getExamById(long examId) throws SQLException {

        String query = "SELECT * FROM exams WHERE id = ?";

        Connection connection =
                DBConfig.getInstance().connection();

        try (PreparedStatement preparedStatement =
                     connection.prepareStatement(query)) {

            preparedStatement.setLong(1, examId);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                if (resultSet.next()) {

                    Exam exam = new Exam();

                    exam.setId(resultSet.getLong("id"));

                    exam.setActive(
                            resultSet.getBoolean("active")
                    );

                    exam.setCalculatorEnabled(
                            resultSet.getBoolean("calculator_enabled")
                    );

                    Timestamp createdAt =
                            resultSet.getTimestamp("created_at");

                    if (createdAt != null) {
                        exam.setCreatedAt(
                                createdAt.toLocalDateTime()
                        );
                    }

                    exam.setDefaultPenaltyPerWrong(
                            resultSet.getBigDecimal(
                                    "default_penalty_per_wrong"
                            )
                    );

                    exam.setDescription(
                            resultSet.getString("description")
                    );

                    exam.setDurationMinutes(
                            resultSet.getInt("duration_minutes")
                    );

                    exam.setExamCode(
                            resultSet.getString("exam_code")
                    );

                    exam.setExamType(
                            resultSet.getString("exam_type")
                    );

                    exam.setPrice(
                            resultSet.getBigDecimal("price")
                    );

                    Timestamp scheduledAt =
                            resultSet.getTimestamp("scheduled_at");

                    if (scheduledAt != null) {
                        exam.setScheduledAt(
                                scheduledAt.toLocalDateTime()
                        );
                    }

                    exam.setTitle(
                            resultSet.getString("title")
                    );

                    exam.setTotalMarks(
                            resultSet.getInt("total_marks")
                    );

                    exam.setUseDefaultPenaltyPerSubject(
                            resultSet.getBoolean(
                                    "use_default_penalty_per_subject"
                            )
                    );

                    exam.setWrongAnswerPenaltyEnabled(
                            resultSet.getBoolean(
                                    "wrong_answer_penalty_enabled"
                            )
                    );

                    long createdBy =
                            resultSet.getLong("created_by");

                    exam.setCreatedBy(
                            resultSet.wasNull() ? null : createdBy
                    );

                    return exam;
                }
            }
        }

        return null;
    }

    public long insertExam(Exam exam) throws SQLException {

        String query = """
            INSERT INTO exams (
                active,
                calculator_enabled,
                created_at,
                default_penalty_per_wrong,
                description,
                duration_minutes,
                exam_code,
                exam_type,
                price,
                scheduled_at,
                title,
                total_marks,
                use_default_penalty_per_subject,
                wrong_answer_penalty_enabled,
                created_by
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        Connection connection = DBConfig.getInstance().connection();

        try (PreparedStatement statement = connection.prepareStatement(
                query, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setBoolean(1, exam.getActive());
            statement.setBoolean(2, exam.getCalculatorEnabled());
            statement.setTimestamp(3, Timestamp.valueOf(exam.getCreatedAt()));

            statement.setBigDecimal(4, exam.getDefaultPenaltyPerWrong());
            statement.setString(5, exam.getDescription());
            statement.setInt(6, exam.getDurationMinutes());
            statement.setString(7, exam.getExamCode());
            statement.setString(8, exam.getExamType());
            statement.setBigDecimal(9, exam.getPrice());

            if (exam.getScheduledAt() != null) {
                statement.setTimestamp(10,
                        Timestamp.valueOf(exam.getScheduledAt()));
            } else {
                statement.setNull(10, java.sql.Types.TIMESTAMP);
            }

            statement.setString(11, exam.getTitle());
            statement.setInt(12, exam.getTotalMarks());
            statement.setBoolean(13, exam.getUseDefaultPenaltyPerSubject());
            statement.setBoolean(14, exam.getWrongAnswerPenaltyEnabled());

            if (exam.getCreatedBy() != null) {
                statement.setLong(15, exam.getCreatedBy());
            } else {
                statement.setNull(15, java.sql.Types.BIGINT);
            }

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }

        throw new SQLException("Exam ID was not generated!");
    }
    public int updateExam(Exam exam) throws SQLException {

        String query = """
            UPDATE exams
            SET title = ?,
                description = ?,
                duration_minutes = ?
            WHERE id = ?
            """;

        Connection connection = DBConfig.getInstance().connection();

        try (PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, exam.getTitle());
            statement.setString(2, exam.getDescription());
            statement.setInt(3, exam.getDurationMinutes());
            statement.setLong(4, exam.getId());

            return statement.executeUpdate();
        }
    }
}