import java.util.Hashtable;
import javax.microedition.lcdui.Image;

/**
 * Toàn bộ HÌNH ẢNH nhân vật và quái vật (pixel art vẽ bằng dữ liệu chữ, KHÔNG cần file ảnh).
 * File này sinh từ công cụ vẽ; muốn đổi hình chỉ cần sửa file này (các file khác không phụ thuộc cách vẽ).
 *
 * Người (p): 0 Tuấn, 1 Hoa, 2 GVCN, 3 Hiệu trưởng, 4 Bạn học, 5 Cảnh sát, 6 côn đồ, 7 trưởng thôn, 8 thợ rèn, 9 y tá, 10 dân làng.
 * Hướng (dir): 0 lên, 1 xuống, 2 trái, 3 phải. Khung (frame): 0 đứng, 1-2 bước.
 * Quái: 9 kiểu (quỷ con, nhện, dơi, sói, cương thi, ma, ác quỷ, người đá, rồng), tô màu theo màu của quái.
 * Ảnh tạo lười (khi cần) và nhớ lại; nếu thiếu bộ nhớ thì trả về null để game vẽ hình dự phòng.
 */
public class Sprites {
    private static final String ROLES = "hHsSewtupoab";
    // thân trên [kiểu][hướng 0 sau/1 trước/2 ngang] : 17 hàng x 14 cột
    private static final String[][][] UP = {
        {{"...hhhhhhhh...", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "...hhhhhhhh...", ".tttttssttttt.", ".tttttttttttt.", ".tttttttttttt.", ".tttttuuttttt.", ".sstttuutttss.", "..ppppsspppp..", "..pppppppppp.."}, {"...hhhhhhhh...", "..hhHHhhHHhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhshhhhshh..", "..hssssssssh..", "..ssssssssss..", "..ssessssess..", "..ssessssess..", "...sssSSsss...", ".tttttssttttt.", ".tttttaattttt.", ".tttttaattttt.", ".tttttuuttttt.", ".sstttuutttss.", "..ppppsspppp..", "..pppppppppp.."}, {"....hhhhhh....", "...hhHHhhhh...", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhssh..", "..hhhhhsssss..", "..hhhhsssssss.", "..hhhhssssess.", "..hhhhssssess.", "...hhhsssssS..", "....ttttt.....", "....ttuutt....", "....ttuutt....", "....ttuutt....", "....ttsstt....", "....pppppp....", "....pppppp...."}},
        {{"...hhhhhhhh...", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "...hhhhhhhh...", ".hhhhhhhhhhhh.", ".hhhhhhhhhhhh.", ".thhhhhhhhhht.", ".tthhhhhhhhtt.", ".stthhhhhhtts.", "..ppppsspppp..", "..pppppppppp.."}, {"...hhhhhhhh...", "..hhHHhhHHhh..", ".hhhhhhhhhhhh.", ".hhhhhhhhhhhh.", ".hhhshhhhshhh.", ".hhsssssssshh.", ".hssssssssssh.", ".hssessssessh.", ".hssessssessh.", ".h.sssSSsss.h.", ".hhtttttttthh.", ".hhtttaattthh.", ".hhtttaattthh.", ".httttsstttth.", ".sttttsstttts.", "..ppppsspppp..", "..pppppppppp.."}, {"....hhhhhh....", "...hhHHhhhh...", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhssh..", "..hhhhhsssss..", ".hhhhhsssssss.", ".hhhhhssssess.", ".hhhhhssssess.", ".hhhhhhsssssS.", ".hhhttttt.....", ".hhhttuutt....", ".hhhttuutt....", "..hhttuutt....", "..htttsstt....", "....pppppp....", "....pppppp...."}},
        {{"..aaaaaaaaaa..", ".aaaaaaaaaaaa.", ".aaaaaaaaaaaa.", ".aaaaaaaaaaaa.", ".aaaaaaaaaaaa.", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "...hhhhhhhh...", ".tttttssttttt.", ".tttttttttttt.", ".tttttttttttt.", ".tttttuuttttt.", ".sstttuutttss.", "..ppppsspppp..", "..pppppppppp.."}, {"..aaaaaaaaaa..", ".aaaaaaaaaaaa.", ".aabaaaaaabaa.", ".aaaaaaaaaaaa.", ".aaaaaaaaaaaa.", "..hssssssssh..", "..ssssssssss..", "..ssessssess..", "..ssessssess..", "...sssSSsss...", ".tttttssttttt.", ".ttaattttaatt.", ".tttttaattttt.", ".tttttaattttt.", ".sstttuutttss.", "..ppppsspppp..", "..pppppppppp.."}, {"....aaaaaa....", "...aaaaaaaa...", "..aaaaabaaaaa.", "..aaaaaaaaaaaa", "..hhhhhhhhh...", "..hhhhhsssss..", "..hhhhsssssss.", "..hhhhssssess.", "..hhhhssssess.", "...hhhsssssS..", "....ttttt.....", "....ttuutt....", "....ttuutt....", "....ttuutt....", "....ttsstt....", "....pppppp....", "....pppppp...."}},
        {{"...hhhhhhhh...", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "...hhhhhhhh...", ".tttttssttttt.", ".tttttttttttt.", ".tttttttttttt.", ".tttttuuttttt.", ".sstttuutttss.", "..ppppsspppp..", "..pppppppppp.."}, {"...hhhhhhhh...", "..hhHHhhHHhh..", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhshhhhshh..", "..hssssssssh..", "..ssssssssss..", "..ssessssess..", "..ssessssess..", "..sshhhhhhss..", ".tttttssttttt.", ".tttttaattttt.", ".tttttaattttt.", ".tttttuuttttt.", ".sstttuutttss.", "..ppppsspppp..", "..pppppppppp.."}, {"....hhhhhh....", "...hhHHhhhh...", "..hhhhhhhhhh..", "..hhhhhhhhhh..", "..hhhhhhhssh..", "..hhhhhsssss..", "..hhhhsssssss.", "..hhhhssssess.", "..hhhhssssess.", "...hhhshhhhS..", "....ttttt.....", "....ttuutt....", "....ttuutt....", "....ttuutt....", "....ttsstt....", "....pppppp....", "....pppppp...."}}
    };
    // chân [kiểu chân][hướng][khung] : 5 hàng
    private static final String[][][][] LG = {
        {{{"...ppp..ppp...", "...ppp..ppp...", "...ppp..ppp...", "...ooo..ooo...", "...ooo..ooo..."}, {"...ppp..ppp...", "...ppp..ppp...", "...ppp..ppp...", "...ppp..ooo...", "...ooo........"}, {"...ppp..ppp...", "...ppp..ppp...", "...ppp..ppp...", "...ooo..ppp...", "........ooo..."}}, {{"...ppp..ppp...", "...ppp..ppp...", "...ppp..ppp...", "...ooo..ooo...", "...ooo..ooo..."}, {"...ppp..ppp...", "...ppp..ppp...", "...ppp..ppp...", "...ppp..ooo...", "...ooo........"}, {"...ppp..ppp...", "...ppp..ppp...", "...ppp..ppp...", "...ooo..ppp...", "........ooo..."}}, {{"....pppp......", "....pppp......", "....pppp......", "....oooo......", "....ooooo....."}, {"....pppp......", "...ppp.ppp....", "..ppp...ppp...", "..ooo...ooo...", "..oo....ooo..."}, {"....pppp......", "...ppp.ppp....", "..ppp...ppp...", "..ooo...ooo...", "...oo...ooo..."}}},
        {{{"..pppppppppp..", "..pppppppppp..", "....ss..ss....", "....ss..ss....", "....oo..oo...."}, {"..pppppppppp..", "..pppppppppp..", "....ss..ss....", "....ss..oo....", "....oo........"}, {"..pppppppppp..", "..pppppppppp..", "....ss..ss....", "....oo..ss....", "........oo...."}}, {{"..pppppppppp..", "..pppppppppp..", "....ss..ss....", "....ss..ss....", "....oo..oo...."}, {"..pppppppppp..", "..pppppppppp..", "....ss..ss....", "....ss..oo....", "....oo........"}, {"..pppppppppp..", "..pppppppppp..", "....ss..ss....", "....oo..ss....", "........oo...."}}, {{"...pppppppp...", "...pppppppp...", "....ssss......", "....ssss......", "....ooooo....."}, {"...pppppppp...", "...pppppppp...", "....ss.ss.....", "...ss...ss....", "...oo...ooo..."}, {"...pppppppp...", "...pppppppp...", "....ss.ss.....", "...ss...ss....", "...ooo..oo...."}}}
    };
    private static final int[][] PAL = {
        {0x3A2A1A, 0x6A5038, 0xF2C9A0, 0xC9856A, 0x101018, 0xFFFFFF, 0x2F6FD0, 0x244F9A, 0x2E3350, 0x222222, 0xF0F0F0, 0xFFD23F},
        {0x2A1A1A, 0x5A3A3A, 0xF6D2B0, 0xD9917A, 0x101018, 0xFFFFFF, 0xF4F4F4, 0xC8C8D0, 0x2A3A7A, 0x5A3A2A, 0xE04060, 0xFFD23F},
        {0x6A6A6A, 0x9A9A9A, 0xF0C49A, 0xC98A66, 0x101018, 0xFFFFFF, 0x3F9F6A, 0x2E7A50, 0x2A3A3A, 0x222222, 0x202020, 0xFFD23F},
        {0xE8E8E8, 0xFFFFFF, 0xEDBE94, 0xC48A64, 0x101018, 0xFFFFFF, 0x7A4A9A, 0x5A3478, 0x3A2A4A, 0x222222, 0x202020, 0xFFD23F},
        {0x8A5A2A, 0xB07A3C, 0xF2C9A0, 0xC9856A, 0x101018, 0xFFFFFF, 0xF0A030, 0xC07A18, 0x3A4A6A, 0xEEEEEE, 0xFFFFFF, 0xFFD23F},
        {0x1A1A1A, 0x3A3A3A, 0xEBBE94, 0xC08560, 0x101018, 0xFFFFFF, 0x5A8AD8, 0x3A62B0, 0x1F2F6A, 0x111111, 0x1F3A7A, 0xFFD23F},
        {0xB02020, 0xE04040, 0xE0AE84, 0xB07A58, 0x101018, 0xFFFFFF, 0x383838, 0x202020, 0x55556A, 0x151515, 0xAA2222, 0xFFD23F},
        {0xEEEEEE, 0xFFFFFF, 0xE8B890, 0xC08560, 0x101018, 0xFFFFFF, 0xAA7722, 0x886618, 0x554422, 0x332211, 0xFFD23F, 0xFFD23F},
        {0x222222, 0x444444, 0xD8A070, 0xA87048, 0x101018, 0xFFFFFF, 0x808080, 0x606060, 0x5A4A3A, 0x222222, 0xE08030, 0xFFD23F},
        {0x5A3A2A, 0x7A5A4A, 0xF6D2B0, 0xD9917A, 0x101018, 0xFFFFFF, 0xF8F8F8, 0xD0D0D8, 0xF0A8B8, 0xFFFFFF, 0xFFFFFF, 0xDD3333},
        {0x553311, 0x775533, 0xE8B890, 0xC08560, 0x101018, 0xFFFFFF, 0x66AA66, 0x488848, 0x7A6A4A, 0x443322, 0xEEDD88, 0xFFD23F}
    };
    private static final int[] STYLE = {0, 1, 0, 3, 0, 2, 0, 3, 0, 2, 0};
    private static final int[] LEGS = {0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0};
    // quái: lưới 24x24 (đã có viền), vai trò màu a b c d e p f g y
    private static final String[][] MON = {
        {"........................",
        ".....d............d.....",
        "....dgd..........dgd....",
        "....dggd........dggd....",
        "....dggd........dggd....",
        "....dgggd......dgggd....",
        ".....dggd...d..dgggd....",
        ".....dgggdddcddgggd.....",
        "..d..dggacccaccaagd..d..",
        ".dcdddgaaaaaaaaaabdddcd.",
        "..dccdcaaeaaaaaeaacccd..",
        "..dcacaaeeeaaaeeeaaabd..",
        "...dcaaeeppeaeppeeabd.d.",
        "...dcaaaeeeaaaeeeaabddfd",
        "...dcaaaaeaaaaaeaaaacdcd",
        "....dcaaaaaacaaaaaabdcd.",
        "....dcaapppppppppaabdcd.",
        "....dcaaagcccccgaaabcd..",
        ".....dcacccccccccabdd...",
        "......dcaccccccaabd.....",
        ".....dcaaaaccaaaabd.....",
        "....dcaaaaabbaaaaacd....",
        ".....dcbabbddcbabbd.....",
        "......ddcdd..ddcdd......"},
        {"........................",
        "........................",
        "........................",
        "........................",
        "............d...........",
        "..........ddcdd.........",
        ".........dccaccd........",
        "..d.....dcffaffcd....d..",
        ".dbd...dcaaaaaaacd..dbd.",
        "..dbdd..dgaaaagbd.ddbd..",
        "...dbbd..dcaaabd.dbbd...",
        "....ddbddcaaaaacdbdd....",
        "......dbcaaafaaacd......",
        ".ddddddcaaaafaaaacddddd.",
        "dbbbbbbaaaafffaaaabbbbbd",
        ".dddddcaaaaafaaaaabdddd.",
        "......dcaaaafaaaabd.....",
        "....ddbbaaaafaaaabdd....",
        "...dbbddcaaaaaaabdbbd...",
        "..dbdddbdcbbabbbbdddbd..",
        ".dbd.dbd.dddcddddbd.dbd.",
        "..d.dbd.....d....dbd.d..",
        "...dbd............dbd...",
        "....d..............d...."},
        {"........................",
        "........................",
        "........d.......d.......",
        ".......dcd.....dcd......",
        ".d.....dcd..d..dcd....d.",
        "dbd....dccddcddcbd...dbd",
        "dbbdd.dcbaccaccabcdddbbd",
        "dbbbbddddcaaaaabdddbbbbd",
        ".dbbbbbdcafaafaacdbbbbbd",
        ".dbbbbbbdcaaaaabdbbbbbd.",
        ".dbbbbbbbdcggaabbbbbbbd.",
        ".dbbbbbbbbaaaaabbbbbbbd.",
        ".dbbbbbbbbaaaaabbbbbbbd.",
        ".dbbbbbbbaaaaaaabbbbbbd.",
        "dbbbbbbbbbaaaaabbbbbbbbd",
        "dbbbddbbbbaaaaabbbbdbbbd",
        ".ddd.dbbbbbaaabbbbd.ddd.",
        ".....dbbbddcabdbbd......",
        "......ddd..dcd.dd.......",
        "............d...........",
        "........................",
        "........................",
        "........................",
        "........................"},
        {"...d................d...",
        "..dcd..............dcd..",
        "..dccd............dcbd..",
        "..dcacd.....d....dcabd..",
        "..dcaacdddddcddddcaabd..",
        "..dcaabdccccaccccaaabd..",
        "..dcaaacaaaaaaaaaaaabd..",
        "..dcaaaaaaaaaaaaaaaabd..",
        "..dcaaaayaaaaaayaaaabd..",
        "..dcaaaypyaaaaypyaaabd..",
        "...dcayypyyaayypyyaabd..",
        "...dcaaypyaaaaypyaaabd..",
        "..dcaaaayaaaaaayaaaaacd.",
        "...dcaaaaaaacaaaaaaabd..",
        "...dcaaaaccppcccaaaabd..",
        "...dcaaacccppccccaaabd..",
        "....dcaacccccccccaabd...",
        "....dcbcccccccccccbbd...",
        ".....ddccccccccccbdd....",
        ".......dpgppppgpcd......",
        "........dgccccgcd.......",
        ".........dddcddd........",
        "............d...........",
        "........................"},
        {"........................",
        ".......dddddddddd.......",
        "......dppppppppppd......",
        "......dppppppppppd......",
        "......dppppppppppd......",
        "......dppppppppppd......",
        ".....dppppppppppppd.....",
        ".....dpppppeeeppppd.....",
        "......dddcaefeabdd......",
        "........dcaeeeabd.......",
        ".......dcppefeppcd......",
        "........dcaeeeabd.......",
        "........dcaeeeabd.......",
        ".....dddbbaaaaabbdd.....",
        "..dddcccbbbfffbbbccddd..",
        ".dcccaaabbbbbbbbbaacccd.",
        ".dcaaabbbbbbbbbbbbaaabd.",
        ".dcbbbdbbbbbbbbbbbbbbbd.",
        "..dddddbbbbbbbbbbbdddd..",
        "......dbbbbbbbbbbbd.....",
        "......dbbbbbbbbbbbd.....",
        ".....dbbbbbbbbbbbbbd....",
        ".....dbbbbbbbbbbbbbd....",
        "......ddddddddddddd....."},
        {"........................",
        "............d...........",
        ".........dddcddd........",
        ".......ddcccacccdd......",
        "......dccaaaaaaaccd.....",
        ".....dcaaaaaaaaaaacd....",
        ".....dcaaaaaaaaaaabd....",
        "....dcaaapaaaaapaaacd...",
        "....dcaapppaaapppaabd...",
        "....dcaapepaaapepaabd...",
        "...dcaapppppapppppaacd..",
        "...dcaaapppaaapppaabd...",
        "..ddcaaapppaaapppaabdd..",
        ".dccaaaaapaaaaapaaaaccd.",
        "..dcaaaaaaaapaaaaaaabd..",
        "...dcaaaaaapppaaaaabd...",
        "...dcaaaaapppppaaaabd...",
        "...dcaaaaaapppaaaaabd...",
        "...dcaaaaaaapaaaaaabd...",
        "...dcaaaaaaaaaaaaaaacd..",
        "...dcaaabaaabaaabaaabd..",
        "....dcabdcabdcabdcabd...",
        ".....dcd.dcd.dcd.dcd....",
        "......d...d...d...d....."},
        {"........................",
        ".....d............d.....",
        ".ddddgd..........dgdddd.",
        "dggggggd....d...dggggggd",
        ".dgggggd.dddcddddgggggd.",
        ".dggggggdcccacccggggggd.",
        "..dgggggcaaaaaaaaggggd..",
        "...dgggaaaaaaaaaaaggd...",
        "...dgggyaaaaaaaayaggd...",
        "....ddcyyyyaayyyyabd....",
        "......dcaaaaaaaaabd.....",
        "..dddddcaaaaaaaaabdddd..",
        ".dppppppappppppaapppppd.",
        ".dpppppppagaagaappppppd.",
        ".dppppppccccacccbpppppd.",
        ".dpppppbccccccccbbppppd.",
        ".dpppabbbbbbbbbbbbapppd.",
        ".dppaaabbbbbbbbbbaaappd.",
        "dppaaaaabbbbbbbbaaaaappd",
        "dpppaaabbbbbbbbbbaaapppd",
        "dppppabbbbbbbbbbbbappppd",
        "dppppppbbbbbbbbbbbpppppd",
        "dpppppppbbbbbbbbbppppppd",
        ".dddddddddddbdddddddddd."},
        {"........................",
        "........................",
        ".........dddddd.........",
        "........dccccccd........",
        "........dcaaaabd........",
        "........dcfaafbd........",
        "........dcaaaabd........",
        "........dcappabd........",
        "..dddddddcaaaabddddddd..",
        ".dcccccccaaaaaacccccccd.",
        ".dcaaaaaaaaaaaaaaaaaabd.",
        ".dcaaaaabaaaaaaaaaaaabd.",
        ".dcaabaaaaaaaabaaaaaabd.",
        ".dcaaaaaaaaaaaaaaaababd.",
        ".dcaaaaaaaaaaaaaaaaaabd.",
        ".dcaaaaaaabaaaaaaaaaabd.",
        ".dcaaaaaaaaaaaaaaaaaabd.",
        ".dcaaaaaaaaaaaabaaaaabd.",
        ".dcaaaaaabaaaaaaaaaaabd.",
        "dcaaaaabaaaaaaaabaaaaacd",
        ".dcaaabdcaaaaaabdcaaabd.",
        ".dcbabbdcaaaaaabdcbabbd.",
        "..ddcdddcbbbbbbbdddcdd..",
        "....d...dddddddd...d...."},
        {"........................",
        "......d..........d......",
        ".....dgd........dgd.....",
        ".....dggd......dggd.....",
        ".....dggd......dggd.....",
        ".d...dgggd..d.dgggd...d.",
        "dbdd..dgggddcdgggd..ddbd",
        "dbbbd.dggaccacaagd.dbbbd",
        "dbbbbddgaaaaaaaabddbbbbd",
        "dbbbbbbaaaaaaaaaacbbbbbd",
        "dbbbbbbaayaaaayaaabbbbbd",
        "dbbbbbbyypyyyypyyabbbbbd",
        "dbbbbbaaayaaaayaaaabbbbd",
        "dbbbbbbaaaaaaaaaaabbbbbd",
        "dbbbbbbaaaaacaaaaabbbbbd",
        ".ddbbbbaaacccccaaabbbdd.",
        "...dbbbbaccpcpccabbdd...",
        "....ddbbcccccccccbd.....",
        "......dddcccccccdd......",
        ".........dcccccd........",
        "........dffyffffd.......",
        ".........dffyffd........",
        "..........dfffd.........",
        "...........ddd.........."}
    };
    private static final String MROLES = "abcdepfgy.";

    private static Image[][][] cache = new Image[11][4][3];
    private static Hashtable table = new Hashtable();

    // ------------------------------------------------------------ người

    private static int[] personPx(int p, int dir, int frame) {
        int view = dir == 0 ? 0 : (dir == 1 ? 1 : 2);
        String[] up = UP[STYLE[p]][view];
        String[] lg = LG[LEGS[p]][view][frame];
        char[][] g = new char[24][16];
        for (int y = 0; y < 24; y++) for (int x = 0; x < 16; x++) g[y][x] = '.';
        for (int r = 0; r < 17; r++) for (int c = 0; c < 14; c++) g[r + 1][c + 1] = up[r].charAt(c);
        for (int r = 0; r < 5; r++) for (int c = 0; c < 14; c++) g[r + 18][c + 1] = lg[r].charAt(c);
        char[][] o = new char[24][16];
        for (int y = 0; y < 24; y++) {
            for (int x = 0; x < 16; x++) {
                o[y][x] = g[y][x];
                if (g[y][x] == '.') {
                    if ((x > 0 && g[y][x - 1] != '.') || (x < 15 && g[y][x + 1] != '.')
                            || (y > 0 && g[y - 1][x] != '.') || (y < 23 && g[y + 1][x] != '.')) o[y][x] = 'k';
                }
            }
        }
        int[] px = new int[16 * 24];
        for (int y = 0; y < 24; y++) {
            for (int x = 0; x < 16; x++) {
                char ch = o[y][x];
                int v = 0;
                if (ch == 'k') v = 0xFF101018;
                else if (ch != '.') v = 0xFF000000 | PAL[p][ROLES.indexOf(ch)];
                px[y * 16 + (dir == 2 ? 15 - x : x)] = v;
            }
        }
        return px;
    }

    private static int[] scale(int[] src, int sw, int sh, int dw, int dh) {
        if (sw == dw && sh == dh) return src;
        int[] d = new int[dw * dh];
        for (int y = 0; y < dh; y++) {
            int sy = y * sh / dh;
            for (int x = 0; x < dw; x++) d[y * dw + x] = src[sy * sw + x * sw / dw];
        }
        return d;
    }

    /** Viền tối 1px và viền sáng phía trên để hình nổi, rõ nét. */
    private static int[] sharp(int[] p, int w, int h) {
        int[] o = new int[p.length];
        for (int i = 0; i < p.length; i++) {
            int x = i % w, y = i / w;
            boolean up = y > 0 && (p[i - w] >>> 24) != 0;
            if ((p[i] >>> 24) != 0) o[i] = up ? p[i] : 0xFF000000 | mul(p[i] & 0xFFFFFF, 135);
            else if (up || (y < h - 1 && (p[i + w] >>> 24) != 0) || (x > 0 && (p[i - 1] >>> 24) != 0)
                    || (x < w - 1 && (p[i + 1] >>> 24) != 0)) o[i] = 0xFF101018;
        }
        return o;
    }

    private static int[] gray(int[] src) {
        int[] d = new int[src.length];
        for (int i = 0; i < src.length; i++) {
            int c = src[i];
            if ((c >>> 24) == 0) continue;
            int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
            int l = (r * 3 + g * 5 + b * 2) / 10 * 6 / 10 + 40;
            d[i] = 0xFF000000 | (l << 16) | (l << 8) | l;
        }
        return d;
    }

    /** Người ở kích thước gốc 16x24. */
    public static Image person(int p, int dir, int frame) {
        try {
            if (cache[p][dir][frame] == null) cache[p][dir][frame] = Image.createRGBImage(sharp(personPx(p, dir, frame), 16, 24), 16, 24, true);
            return cache[p][dir][frame];
        } catch (Throwable e) {
            return null;
        }
    }

    /** Người đứng quay mặt sang trái, phóng to tới w x h (dùng trong trận đánh, màn hình tiêu đề). Gray = đã gục. */
    public static Image personBig(int p, int w, int h, boolean gr) {
        String key = "p" + p + "_" + w + "_" + h + (gr ? "g" : "");
        try {
            Image im = (Image) table.get(key);
            if (im == null) {
                int[] px = scale(personPx(p, 1, 0), 16, 24, w, h);
                px = sharp(px, w, h);
                if (gr) px = gray(px);
                im = Image.createRGBImage(px, w, h, true);
                table.put(key, im);
            }
            return im;
        } catch (Throwable e) {
            return null;
        }
    }

    /** Người quay mặt sang trái (đứng trong trận đánh). */
    public static Image personFight(int p, int w, int h, boolean gr) {
        int face = p == 6 ? 3 : 2; // côn đồ đứng bên trái nên quay sang phải
        String key = "f" + p + "_" + w + "_" + h + (gr ? "g" : "");
        try {
            Image im = (Image) table.get(key);
            if (im == null) {
                int[] px = scale(personPx(p, face, 0), 16, 24, w, h);
                px = sharp(px, w, h);
                if (gr) px = gray(px);
                im = Image.createRGBImage(px, w, h, true);
                table.put(key, im);
            }
            return im;
        } catch (Throwable e) {
            return null;
        }
    }

    // ------------------------------------------------------------ quái

    /** Chọn kiểu hình theo tên quái. */
    public static int artFor(String n) {
        if (has(n, "Thiết Giáp")) return 7;
        if (has(n, "Độc Nhện")) return 1;
        if (has(n, "Hỏa Long")) return 8;
        if (has(n, "Ảnh Ma")) return 5;
        if (has(n, "Yêu Vương")) return 6;
        if (has(n, "nhện") || has(n, "Sâu") || has(n, "Đỉa") || has(n, "Vi khuẩn") || has(n, "Sứa") || has(n, "Cua")) return 1;
        if (has(n, "Dơi")) return 2;
        if (has(n, "Sói") || has(n, "Chó") || has(n, "Heo") || has(n, "Yeti") || has(n, "Gà")) return 3;
        if (has(n, "Cương thi")) return 4;
        if (has(n, "Ma") || has(n, "Hồn") || has(n, "xương") || has(n, "Phạm nhân")) return 5;
        if (has(n, "Golem") || has(n, "Robot") || has(n, "Máy") || has(n, "Xe đẩy") || has(n, "Cống") || has(n, "Nấm")
                || has(n, "Cá sấu") || has(n, "Quái hang")) return 7;
        if (has(n, "Quái") || has(n, "Quỷ binh") || has(n, "Quỷ buôn") || has(n, "Tên trộm") || has(n, "Bệnh nhân")
                || has(n, "Võ sĩ") || has(n, "Tướng")) return 6;
        return 0;
    }

    /** Quái là người (côn đồ) thì trả về mã người, ngược lại -1. */
    public static int humanFor(String n) {
        if (has(n, "Côn đồ") || has(n, "côn đồ")) return 6;
        return -1;
    }

    private static boolean has(String s, String k) {
        return s.indexOf(k) >= 0;
    }

    private static int mul(int c, int k) {
        int r = Math.min(255, ((c >> 16) & 255) * k / 100);
        int g = Math.min(255, ((c >> 8) & 255) * k / 100);
        int b = Math.min(255, (c & 255) * k / 100);
        return (r << 16) | (g << 8) | b;
    }

    /** Hình quái cỡ size x size, tô theo màu col. */
    public static Image monster(String name, int col, int size) {
        String key = "m" + artFor(name) + "_" + col + "_" + size;
        try {
            Image im = (Image) table.get(key);
            if (im == null) {
                String[] d = MON[artFor(name)];
                int[] pal = {col, mul(col, 62), Math.min(0xFFFFFF, mul(col, 130) | 0x202020), 0x14101C, 0xFFFFFF, 0x14101C,
                        0xFF3333, 0xEEEEDD, 0xFFDD33};
                int[] px = new int[24 * 24];
                for (int y = 0; y < 24; y++) {
                    for (int x = 0; x < 24; x++) {
                        int i = MROLES.indexOf(d[y].charAt(x));
                        px[y * 24 + x] = (i < 0 || i >= 9) ? 0 : (0xFF000000 | pal[i]);
                    }
                }
                im = Image.createRGBImage(sharp(scale(px, 24, 24, size, size), size, size), size, size, true);
                if (table.size() > 60) table.clear();
                table.put(key, im);
            }
            return im;
        } catch (Throwable e) {
            return null;
        }
    }
}
