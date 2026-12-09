package pl.mikomak.departour.util;

import java.util.Map;

public final class SeatNumerationUtil {

    private final static Map<Character, Integer> ARRANGEMENT =
            Map.of('A', 1, 'B', 2, 'C', 3, 'D', 4, 'E', 5, 'F', 6);

    public static int toSeatNumber(String seat) {
        int seatLetterIndex = seat.length()-1;
        char seatLetter = Character.toUpperCase(seat.charAt(seatLetterIndex));
        int row = Integer.parseInt(seat.substring(0, seatLetterIndex));
        return (row - 1) * ARRANGEMENT.size() + ARRANGEMENT.get(seatLetter);
    }

    private SeatNumerationUtil() { }
}
