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
    void shouldConvertToSixthSeatNumber() {
        String seat = "1F";
        int seatNumber = SeatNumerationUtil.toSeatNumber(seat);
        assert (seatNumber == 6);
    }

    @Test
    void shouldConvertToSeventhSeatNumber() {
        String seat = "2A";
        int seatNumber = SeatNumerationUtil.toSeatNumber(seat);
        assert (seatNumber == 7);
    }

    @Test
    void shouldConvertToSixtySevenSeatNumber() {
        String seat = "12A";
        int seatNumber = SeatNumerationUtil.toSeatNumber(seat);
        assert (seatNumber == 67);
    }

    @Test
    void shouldConvertToThreeHundredAndTwoNumber() {
        String seat = "51B";
        int seatNumber = SeatNumerationUtil.toSeatNumber(seat);
        assert (seatNumber == 302);
    }

}
