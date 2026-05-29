package Application.Everything.Repositories;

import Application.Everything.Entities.Point;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PointRepository extends CrudRepository<Point, Long> {

    @Query("""
            SELECT *
            FROM point p
            WHERE p.user_id = :userId
            ORDER BY p.id DESC
    """)
    List<Point> findPointsByUserId(Long userId);

    @Modifying
    @Query("""
            DELETE FROM point
            WHERE user_id = :userId
    """)
    void deletePointsByUserId(Long userId);

}
