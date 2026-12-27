
package com.krikbuzz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.krikbuzz.entity.Match;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
}
