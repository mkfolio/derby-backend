package iosolution.com.derby.repository;

import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.Fights;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;
import java.util.Optional;

@Repository
@RepositoryRestResource(collectionResourceRel = "fights", path = "fights")
@CrossOrigin(origins = "http://localhost:4200")
public interface FightsRepository extends JpaRepository<Fights, Integer> {
    void deleteByEventId(Events eventId);
    Fights findByEventId(Events eventsId);
    List<Fights> findAllByEventId(Events eventId);
    Fights findAllByEventIdAndFightNumber(Events eventId,Integer fightNumber);
    Optional<Fights> findByFightNumber(int fightNumber);

    int countByEventId_EventId(int eventId);


    void deleteByEventId_EventIdAndFightNumberGreaterThan(int eventId, int fightNumber);
}
