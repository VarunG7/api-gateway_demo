package com.microserrvices.member.service;

import com.microserrvices.member.model.Member;
import com.microserrvices.member.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    @Test
    void registerMember_setsDefaultsAndActivatesAccount() {
        Member member = new Member(null, "Alice", "alice@example.com", null, false);
        when(memberRepository.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0));

        Member saved = memberService.registerMember(member);

        assertThat(saved.getId()).isNotBlank();
        assertThat(saved.getMembershipType()).isEqualTo("STANDARD");
        assertThat(saved.isActive()).isTrue();
    }

    @Test
    void validateMembership_returnsTrueOnlyForActiveMember() {
        when(memberRepository.findById("m1"))
                .thenReturn(Optional.of(new Member("m1", "Alice", "alice@example.com", "PREMIUM", true)));
        when(memberRepository.findById("m2"))
                .thenReturn(Optional.of(new Member("m2", "Bob", "bob@example.com", "STANDARD", false)));
        when(memberRepository.findById("missing")).thenReturn(Optional.empty());

        assertThat(memberService.validateMembership("m1")).isTrue();
        assertThat(memberService.validateMembership("m2")).isFalse();
        assertThat(memberService.validateMembership("missing")).isFalse();
    }

    @Test
    void updateStatus_updatesExistingMember() {
        Member existing = new Member("m1", "Alice", "alice@example.com", "PREMIUM", true);
        when(memberRepository.findById("m1")).thenReturn(Optional.of(existing));
        when(memberRepository.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Member> updated = memberService.updateStatus("m1", false);

        assertThat(updated).isPresent();
        assertThat(updated.get().isActive()).isFalse();
    }
}
