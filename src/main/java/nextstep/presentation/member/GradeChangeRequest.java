package nextstep.presentation.member;

import lombok.Getter;
import lombok.NoArgsConstructor;
import nextstep.domain.member.Grade;

@Getter
@NoArgsConstructor
public class GradeChangeRequest {

    private Grade grade;
}
