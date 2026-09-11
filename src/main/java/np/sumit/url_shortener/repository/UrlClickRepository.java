package np.sumit.url_shortener.repository;

import np.sumit.url_shortener.entity.Url;
import np.sumit.url_shortener.entity.UrlClick;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UrlClickRepository extends JpaRepository<UrlClick, Long> {

    List<UrlClick> findByUrlOrderByClickedAtDesc(Url url);
}
