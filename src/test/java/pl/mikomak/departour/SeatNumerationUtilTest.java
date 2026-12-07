package pl.mikomak.departour;

import org.junit.jupiter.api.Test;
import pl.mikomak.departour.util.SeatNumerationUtil;

class SeatNumerationUtilTest {

    @Test
    void shouldConvertToFirstSeatNumber() {
        String seat = "1A";
        int seatNumber = SeatNumerationUtil.toSeatNumber(seat);
        assert (seatNumber == 1);
    }

    @Test
    void shouldConvertToFourthSeatNumber() {
        String seat = "1D";
        int seatNumber = SeatNumerationUtil.toSeatNumber(seat);
        assert (seatNumber == 4);
    }

    @Test
    void shouldConvertToFifthSeatNumber() {
        String seat = "2A";
        int seatNumber = SeatNumerationUtil.toSeatNumber(seat);
        assert (seatNumber == 5);
    }

    @Test
    void shouldConvertToFortyFiveSeatNumber() {
        String seat = "12A";
        int seatNumber = SeatNumerationUtil.toSeatNumber(seat);
        assert (seatNumber == 45);
    }

    @Test
    void shouldConvertToThreeHundredAndTwoNumber() {
        String seat = "76B";
        int seatNumber = SeatNumerationUtil.toSeatNumber(seat);
        assert (seatNumber == 302);
    }

}
