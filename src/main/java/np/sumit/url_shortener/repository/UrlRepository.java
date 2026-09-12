package np.sumit.url_shortener.repository;

import np.sumit.url_shortener.entity.Url;
import np.sumit.url_shortener.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UrlRepository extends JpaRepository<Url, Long> {
    boolean existsByShortCode(String shortCode);

    Optional<Url> findByShortCode(String shortCode);

    List<Url> findAllByUser(User user);
}
