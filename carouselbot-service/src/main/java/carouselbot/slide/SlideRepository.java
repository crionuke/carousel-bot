package carouselbot.slide;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class SlideRepository implements PanacheRepository<Slide> {

    public List<Slide> findByTaskIdOrderByName(final long taskId) {
        return list("taskId = ?1 order by name", taskId);
    }

    public List<String> findNamesByTaskIdOrderByName(final long taskId) {
        return getEntityManager()
                .createQuery("select s.name from Slide s where s.taskId = :taskId order by s.name", String.class)
                .setParameter("taskId", taskId)
                .getResultList();
    }
}
