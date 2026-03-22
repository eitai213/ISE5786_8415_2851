package primitives;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import primitives.*;

public class PointTest {
    /** (1,0,0) used in point tests */
    private static final Point POINT_1 = new Point(1, 0, 0);
    /** (0,0,0) used in point tests */
    private static final Point POINT_0 = new Point(0, 0, 0);
    /** (3,2,1) used in point tests */
    private static final Point POINT_2 = new Point(3, 2, 1);
    /** (2,2,0) used in point tests */
    private static final Point POINT_3 = new Point(2, 2, 0);
    private static final double DELTA = 1e-6;


    @Test
    void testDistance(){
        // EP01:
        assertEquals(POINT_2.distance(POINT_2),0, DELTA);
        assertEquals(POINT_3.distance(POINT_0), 4, DELTA);

    }


}
