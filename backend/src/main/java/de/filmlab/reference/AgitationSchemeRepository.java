package de.filmlab.reference;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AgitationSchemeRepository extends JpaRepository<AgitationScheme, String> {

	List<AgitationScheme> findAllByOrderByIdAsc();

}
