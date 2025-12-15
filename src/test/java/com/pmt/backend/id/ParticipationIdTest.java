package com.pmt.backend.id;

import static org.junit.jupiter.api.Assertions.*;

import com.pmt.backend.model.id.ParticipationId;
import com.pmt.backend.model.id.TacheAssigneeId;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

@ActiveProfiles("test")
class ParticipationIdTest {

    @Test
    void testGettersSetters() {
        ParticipationId id = new ParticipationId();
        UUID utilisateurId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();

        id.setUtilisateurId(utilisateurId);
        id.setProjetId(projetId);

        assertEquals(utilisateurId, id.getUtilisateurId());
        assertEquals(projetId, id.getProjetId());
    }

    @Test
    void testEqualsAndHashCode() {
        UUID utilisateurId1 = UUID.randomUUID();
        UUID projetId1 = UUID.randomUUID();

        UUID utilisateurId2 = UUID.randomUUID();
        UUID projetId2 = UUID.randomUUID();

        ParticipationId id1 = new ParticipationId(utilisateurId1, projetId1);
        ParticipationId id2 = new ParticipationId(utilisateurId1, projetId1);
        ParticipationId id3 = new ParticipationId(utilisateurId2, projetId2);
        ParticipationId id4 = new ParticipationId(utilisateurId1, projetId2);

        assertEquals(id1, id1);
        assertEquals(id1.hashCode(), id1.hashCode());

        assertEquals(id1, id2);
        assertEquals(id1.hashCode(), id2.hashCode());

        assertNotEquals(id1, id3);
        assertNotEquals(id1, id4);

        assertNotEquals(id1, null);
        assertNotEquals(id1, new Object());
    }
}