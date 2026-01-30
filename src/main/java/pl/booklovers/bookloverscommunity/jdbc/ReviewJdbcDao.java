package pl.booklovers.bookloverscommunity.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import pl.booklovers.bookloverscommunity.dto.RatingDistributionRow;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class ReviewJdbcDao {

    private final JdbcTemplate jdbcTemplate;

    public ReviewJdbcDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ======================
    // RowMapper
    // ======================
    private static class SimpleReviewRowMapper implements RowMapper<SimpleReview> {
        @Override
        public SimpleReview mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new SimpleReview(
                    rs.getLong("id"),
                    rs.getInt("rating"),
                    rs.getString("comment")
            );
        }
    }

    // ======================
    // SELECT (query + RowMapper)
    // ======================
    public List<SimpleReview> findAll() {
        String sql = """
            SELECT id, rating, comment
            FROM reviews
        """;

        return jdbcTemplate.query(sql, new SimpleReviewRowMapper());
    }

    // ======================
    // INSERT (update)
    // ======================
    /**
     * Metoda demonstracyjna — używana do spełnienia wymagań JdbcTemplate.
     * Właściwa logika tworzenia recenzji realizowana jest przez JPA.
     */
    public int insert(int rating, String comment, Long userId, Long bookId) {
        String sql = """
            INSERT INTO reviews (rating, comment, user_id, book_id)
            VALUES (?, ?, ?, ?)
        """;

        return jdbcTemplate.update(sql, rating, comment, userId, bookId);
    }

    // ======================
    // UPDATE (update)
    // ======================
    public int update(Long id, int rating, String comment) {
        String sql = """
            UPDATE reviews
            SET rating = ?, comment = ?
            WHERE id = ?
        """;

        return jdbcTemplate.update(sql, rating, comment, id);
    }

    // ======================
    // DELETE (update)
    // ======================
    public int delete(Long id) {
        String sql = "DELETE FROM reviews WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    public List<RatingDistributionRow> getRatingDistribution(Long bookId) {
        String sql = """
        SELECT rating, COUNT(*) AS count
        FROM reviews
        WHERE book_id = ?
        GROUP BY rating
        ORDER BY rating DESC
    """;

        return jdbcTemplate.query(
                sql,
                new Object[]{bookId},
                (rs, rowNum) -> new RatingDistributionRow(
                        rs.getInt("rating"),
                        rs.getLong("count")
                )
        );
    }

}
