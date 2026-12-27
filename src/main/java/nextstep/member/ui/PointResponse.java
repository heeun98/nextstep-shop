package nextstep.member.ui;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nextstep.member.domain.Point;

@Getter
@RequiredArgsConstructor
public class PointResponse {

    private final int points;

    public static PointResponse from(Point point) {
        return new PointResponse(point.value());
    }
}