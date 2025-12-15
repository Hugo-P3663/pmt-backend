package com.pmt.backend.id;

import static org.junit.jupiter.api.Assertions.*;

import com.pmt.backend.model.id.ParticipationId;
import com.pmt.backend.model.id.TacheAssigneeId;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;


@ActiveProfiles("test")
class TacheAssigneeIdTest {

    @Test
    void testGettersSetters() {
        TacheAssigneeId id = new TacheAssigneeId();
        UUID tacheId = UUID.randomUUID();
        UUID utilisateurId = UUID.randomUUID();

        id.setTacheId(tacheId);
        id.setUtilisateurId(utilisateurId);

        assertEquals(tacheId, id.getTacheId());
        assertEquals(utilisateurId, id.getUtilisateurId());
    }

    @Test
    void testEqualsAndHashCode() {
        UUID tacheId1 = UUID.randomUUID();
        UUID utilisateurId1 = UUID.randomUUID();

        UUID tacheId2 = UUID.randomUUID();
        UUID utilisateurId2 = UUID.randomUUID();

        TacheAssigneeId id1 = new TacheAssigneeId(tacheId1, utilisateurId1);
        TacheAssigneeId id2 = new TacheAssigneeId(tacheId1, utilisateurId1);
        TacheAssigneeId id3 = new TacheAssigneeId(tacheId2, utilisateurId2);
        TacheAssigneeId id4 = new TacheAssigneeId(tacheId1, utilisateurId2);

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