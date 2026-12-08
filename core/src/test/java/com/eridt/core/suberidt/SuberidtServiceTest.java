package com.eridt.core.suberidt;

import com.eridt.core.membership.SuberidtMembership;
import com.eridt.core.membership.SuberidtMembershipRepository;
import com.eridt.core.suberidt.dtos.SuberidtRequestDTO;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SuberidtServiceTest {
    private final SuberidtRepository communities = mock(SuberidtRepository.class);
    private final SuberidtMembershipRepository memberships = mock(SuberidtMembershipRepository.class);
    private final SuberidtService service = new SuberidtService(communities, memberships);

    @Test
    void createsCommunityWithItsOwnerAsTheFirstMember() {
        Suberidt community = new Suberidt("java", "Language discussion");
        community.setId(42L);
        when(communities.save(any(Suberidt.class))).thenReturn(community);

        var response = service.createSuberidt(new SuberidtRequestDTO("java", "Language discussion"), 300L, "owner");

        var membership = ArgumentCaptor.forClass(SuberidtMembership.class);
        verify(memberships).save(membership.capture());
        assertSame(community, membership.getValue().getSuberidt());
        assertEquals(300L, membership.getValue().getUserId());
        assertTrue(membership.getValue().isOwner());
        assertEquals(300L, response.ownerId());
        assertEquals(1L, response.memberCount());
    }

    @Test
    void protectsTheOwnerMembershipAndLetsAnOrdinaryMemberLeave() {
        Suberidt community = new Suberidt("java", "Language discussion");
        SuberidtMembership owner = new SuberidtMembership(community, 300L, true);
        SuberidtMembership member = new SuberidtMembership(community, 301L, false);
        when(communities.findById(42L)).thenReturn(Optional.of(community));
        when(memberships.findBySuberidtIdAndUserId(42L, 300L)).thenReturn(Optional.of(owner));
        when(memberships.findBySuberidtIdAndUserId(42L, 301L)).thenReturn(Optional.of(member));

        var conflict = assertThrows(ResponseStatusException.class, () -> service.joinOrLeaveSuberidt(42L, 300L));
        assertEquals(HttpStatus.CONFLICT, conflict.getStatusCode());
        verify(memberships, never()).delete(owner);

        service.joinOrLeaveSuberidt(42L, 301L);
        verify(memberships).delete(member);
    }
}
