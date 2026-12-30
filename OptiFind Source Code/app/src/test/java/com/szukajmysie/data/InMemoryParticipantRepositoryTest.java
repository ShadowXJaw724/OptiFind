package com.szukajmysie.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.szukajmysie.model.Participant;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class InMemoryParticipantRepositoryTest {

    private InMemoryParticipantRepository repo;

    @Before
    public void setUp() {
        repo = new InMemoryParticipantRepository();
    }

    @Test
    public void save_and_findById_works() {
        Participant p = new Participant("p1", "Ala");
        repo.save(p);

        Participant found = repo.findById("p1");
        assertEquals("Ala", found.getName());
    }

    @Test
    public void findById_unknown_returnsNull() {
        assertNull(repo.findById("nie-ma"));
    }

    @Test
    public void findByTeam_filtersCorrectly() {
        Participant a = new Participant("a", "A");
        a.setTeamId("team-1");
        Participant b = new Participant("b", "B");
        b.setTeamId("team-1");
        Participant c = new Participant("c", "C");
        c.setTeamId("team-2");

        repo.save(a);
        repo.save(b);
        repo.save(c);

        List<Participant> team1 = repo.findByTeam("team-1");
        assertEquals(2, team1.size());

        List<Participant> team2 = repo.findByTeam("team-2");
        assertEquals(1, team2.size());
        assertEquals("c", team2.get(0).getId());
    }

    @Test
    public void findByTeam_nullTeamId_returnsEmpty() {
        Participant a = new Participant("a", "A");
        a.setTeamId("team-1");
        repo.save(a);

        assertTrue(repo.findByTeam(null).isEmpty());
    }

    @Test
    public void findByTeam_unknownTeam_returnsEmpty() {
        Participant a = new Participant("a", "A");
        a.setTeamId("team-1");
        repo.save(a);

        assertTrue(repo.findByTeam("team-X").isEmpty());
    }

    @Test
    public void delete_removesParticipant() {
        Participant a = new Participant("a", "A");
        repo.save(a);
        repo.delete("a");

        assertNull(repo.findById("a"));
    }

    @Test
    public void findAll_returnsAll() {
        repo.save(new Participant("a", "A"));
        repo.save(new Participant("b", "B"));

        assertEquals(2, repo.findAll().size());
    }
}