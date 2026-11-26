package view.frame;

/**
 * Every drawing around the frame, in wake order (the order they start moving in step 8).
 *
 * Each picture file is a row of poses, drawn at double size.
 * x, y:           top left corner inside the frame
 * width, height:  size of one pose on screen
 * poses:          how many poses are in the row
 * seconds:        how long one full round takes (used for the animation in step 7)
 */
public enum FrameSprite {

    DEVIL_HAMMER("a_red.png", 1, 2, 135, 237, 8, 1.0),
    DENTIST_TOP("a_den1.png", 201, 2, 162, 108, 8, 0.95),
    MOTH_TOP("a_mot1.png", 154, 27, 47, 40, 3, 0.45),
    STAR_1("a_st1.png", 386, 11, 25, 25, 3, 1.27),
    SPARKLE_2("a_sp2.png", 408, 60, 20, 20, 3, 1.44),
    WORM("a_worm.png", 455, 1, 53, 101, 6, 2.4),
    STAR_2("a_st2.png", 538, 71, 21, 22, 3, 1.44),
    KNIGHT("a_knight.png", 589, 15, 132, 90, 4, 1.2),
    SPARKLE_1("a_sp1.png", 704, 12, 24, 24, 3, 1.27),
    SNAIL("a_snail.png", 697, 21, 100, 71, 4, 2.0),
    SAW("a_saw.png", 844, 8, 117, 230, 4, 0.8),
    SPARKLE_4("a_sp4.png", 870, 278, 20, 20, 3, 1.78),
    FORCEPS("a_forceps.png", 899, 263, 30, 69, 3, 1.7),
    DRILL("a_drill.png", 864, 317, 95, 266, 4, 0.5),
    STAR_4("a_st4.png", 935, 539, 22, 21, 3, 1.78),
    PICK("a_pick.png", 881, 530, 30, 63, 3, 1.4),
    BLOB("a_blob.png", 844, 600, 115, 201, 6, 1.5),
    SPARKLE_5("a_sp5.png", 808, 702, 20, 20, 3, 1.95),
    DENTIST_BOTTOM("a_den2.png", 683, 694, 102, 97, 8, 0.85),
    MOTH_BOTTOM("a_mot2.png", 646, 713, 37, 41, 3, 0.4),
    STAR_5("a_st5.png", 637, 688, 23, 23, 3, 1.95),
    GUIDE("a_guide.png", 154, 710, 125, 69, 3, 0.75),
    STAR_6("a_st6.png", 168, 693, 21, 22, 3, 2.12),
    MOON("a_moon.png", 0, 634, 164, 167, 8, 5.6),
    LILY("a_lily.png", 0, 314, 109, 320, 6, 2.4),
    SPARKLE_3("a_sp3.png", 8, 410, 20, 20, 3, 1.61),
    MIRROR("a_mirror.png", 0, 288, 34, 63, 3, 1.5),
    STAR_3("a_st3.png", 86, 243, 21, 22, 3, 1.61);

    public final String file;
    public final double x;
    public final double y;
    public final double width;
    public final double height;
    public final int poses;
    public final double seconds;

    FrameSprite(String file, double x, double y, double width, double height, int poses, double seconds) {
        this.file = file;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.poses = poses;
        this.seconds = seconds;
    }
}
