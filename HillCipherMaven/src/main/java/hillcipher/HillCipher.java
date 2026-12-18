package hillcipher;

public final class HillCipher {

    public static final int MOD = 26;

    private HillCipher() {
    }

    public static class HasilInvers {
        public boolean valid;
        public long det;
        public int detMod;
        public int gcd;
        public int detInvers = -1;
        public int[][] invers;
        public String langkah;
    }

    public static class HasilProses {
        public String hasil;
        public String langkah;
    }

    public static int[][] matriksMinor(int[][] a, int baris, int kolom) {
        int n = a.length;
        int[][] m = new int[n - 1][n - 1];
        int r = 0;
        for (int i = 0; i < n; i++) {
            if (i == baris) {
                continue;
            }
            int c = 0;
            for (int j = 0; j < n; j++) {
                if (j == kolom) {
                    continue;
                }
                m[r][c++] = a[i][j];
            }
            r++;
        }
        return m;
    }

    public static long determinan(int[][] a) {
        int n = a.length;
        if (n == 1) {
            return a[0][0];
        }
        if (n == 2) {
            return (long) a[0][0] * a[1][1] - (long) a[0][1] * a[1][0];
        }
        long det = 0;
        for (int j = 0; j < n; j++) {
            det += (long) a[0][j] * kofaktor(a, 0, j);
        }
        return det;
    }

    public static long minor(int[][] a, int i, int j) {
        return determinan(matriksMinor(a, i, j));
    }

    public static long kofaktor(int[][] a, int i, int j) {
        long m = minor(a, i, j);
        return ((i + j) % 2 == 0) ? m : -m;
    }

    public static long[][] matriksKofaktor(int[][] a) {
        int n = a.length;
        long[][] c = new long[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                c[i][j] = kofaktor(a, i, j);
            }
        }
        return c;
    }

    public static long[][] adjoin(int[][] a) {
        return transpose(matriksKofaktor(a));
    }

    public static int mod(long x) {
        return (int) Math.floorMod(x, (long) MOD);
    }

    public static int gcd(int a, int b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            int t = a % b;
            a = b;
            b = t;
        }
        return a;
    }

    public static int inversModulo(int a) {
        a = mod(a);
        for (int x = 1; x < MOD; x++) {
            if ((a * x) % MOD == 1) {
                return x;
            }
        }
        return -1;
    }

    public static int[][] inversMatriksMod(int[][] k) {
        int detMod = mod(determinan(k));
        int dInv = inversModulo(detMod);
        if (dInv == -1) {
            throw new IllegalArgumentException("Matriks tidak punya invers modulo 26 (gcd(" + detMod + ", 26) = "
                    + gcd(detMod, MOD) + ").");
        }
        long[][] adj = adjoin(k);
        int n = k.length;
        int[][] inv = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                inv[i][j] = mod((long) dInv * adj[i][j]);
            }
        }
        return inv;
    }

    public static long[][] transpose(long[][] a) {
        int n = a.length;
        long[][] t = new long[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                t[j][i] = a[i][j];
            }
        }
        return t;
    }

    /** Perkalian matriks tanpa modulo. */
    public static long[][] kaliMentah(int[][] a, int[][] b) {
        int n = a.length;
        long[][] c = new long[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                long s = 0;
                for (int t = 0; t < n; t++) {
                    s += (long) a[i][t] * b[t][j];
                }
                c[i][j] = s;
            }
        }
        return c;
    }

    public static HasilInvers analisisKunci(int[][] k) {
        int n = k.length;
        HasilInvers h = new HasilInvers();
        StringBuilder sb = new StringBuilder();

        sb.append("LANGKAH 1 - Matriks kunci K (entri dinormalkan ke 0..25)\n\n");
        sb.append(sejajar("K = ", mat(k))).append('\n');

        sb.append("LANGKAH 2 - Minor (Mij) dan kofaktor (Cij)\n");
        sb.append("Mij = determinan matriks sisa setelah baris i dan kolom j dihapus\n");
        sb.append("Cij = (-1)^(i+j) * Mij\n\n");
        long[][] kof = new long[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int[][] sisa = matriksMinor(k, i, j);
                long m = determinan(sisa);
                long c = ((i + j) % 2 == 0) ? m : -m;
                kof[i][j] = c;
                String nm = "M" + (i + 1) + (j + 1);
                String tanda = ((i + j) % 2 == 0) ? "+1" : "-1";
                sb.append(nm).append(" = ").append(rumusMinor(sisa, m)).append('\n');
                sb.append("C").append(i + 1).append(j + 1).append(" = (-1)^(").append(i + 1).append("+").append(j + 1)
                        .append(") * ").append(nm).append(" = (").append(tanda).append(")(").append(m)
                        .append(") = ").append(c).append("\n\n");
            }
        }
        sb.append(sejajar("C = ", mat(kof))).append('\n');

        sb.append("LANGKAH 3 - Determinan K\n");
        long det = determinan(k);
        if (n == 2) {
            sb.append("det(K) = ad - bc = (").append(k[0][0]).append(")(").append(k[1][1]).append(") - (")
                    .append(k[0][1]).append(")(").append(k[1][0]).append(") = ").append(det).append('\n');
        } else {
            sb.append("Ekspansi kofaktor sepanjang baris 1:\n");
            StringBuilder rumus = new StringBuilder("det(K) = ");
            StringBuilder isi = new StringBuilder("       = ");
            StringBuilder nilai = new StringBuilder("       = ");
            for (int j = 0; j < n; j++) {
                if (j > 0) {
                    rumus.append(" + ");
                    isi.append(" + ");
                    nilai.append(" + ");
                }
                rumus.append("k1").append(j + 1).append("*C1").append(j + 1);
                isi.append("(").append(k[0][j]).append(")(").append(kof[0][j]).append(")");
                nilai.append(kurung((long) k[0][j] * kof[0][j]));
            }
            sb.append(rumus).append('\n').append(isi).append('\n').append(nilai).append('\n');
            sb.append("       = ").append(det).append('\n');
        }
        int dm = mod(det);
        long q = Math.floorDiv(det, (long) MOD);
        sb.append("det(K) mod 26 = ").append(det).append(" mod 26 = ").append(dm).append("   (karena ").append(det)
                .append(" = (").append(q).append(")(26) + ").append(dm).append(")\n\n");

        int g = gcd(dm, MOD);
        h.det = det;
        h.detMod = dm;
        h.gcd = g;
        sb.append("LANGKAH 4 - Syarat K punya invers modulo 26\n");
        sb.append("K punya invers mod 26 jika gcd(det(K) mod 26, 26) = 1\n");
        sb.append("gcd(").append(dm).append(", 26) = ").append(g).append('\n');
        if (g != 1) {
            sb.append("gcd tidak sama dengan 1, maka K TIDAK punya invers modulo 26. Pakai kunci lain.\n");
            h.valid = false;
            h.langkah = sb.toString();
            return h;
        }
        sb.append("gcd = 1, maka K punya invers modulo 26 (kunci VALID).\n\n");

        int dInv = inversModulo(dm);
        long hasilKali = (long) dm * dInv;
        h.detInvers = dInv;
        sb.append("LANGKAH 5 - Invers determinan modulo 26\n");
        sb.append("Cari x sehingga (").append(dm).append(")(x) = 1 (mod 26)\n");
        sb.append("x = ").append(dInv).append(" karena (").append(dm).append(")(").append(dInv).append(") = ")
                .append(hasilKali).append(" = (").append(hasilKali / MOD).append(")(26) + 1\n");
        sb.append("jadi det(K)^-1 = ").append(dInv).append(" (mod 26)\n\n");

        long[][] adj = transpose(kof);
        sb.append("LANGKAH 6 - Adjoin = transpose dari matriks kofaktor\n\n");
        sb.append(sejajar("adj(K) = C^T = ", mat(adj))).append('\n');

        long[][] mentah = new long[n][n];
        int[][] inv = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                mentah[i][j] = (long) dInv * adj[i][j];
                inv[i][j] = mod(mentah[i][j]);
            }
        }
        sb.append("LANGKAH 7 - Invers K modulo 26\n");
        sb.append("K^-1 = det(K)^-1 * adj(K)  (mod 26)\n\n");
        sb.append(sejajar("K^-1 = (" + dInv + ") x ", mat(adj), "  =  ", mat(mentah), "  (mod 26)  =  ", mat(inv)))
                .append('\n');

        long[][] kk = kaliMentah(k, inv);
        int[][] kkMod = new int[n][n];
        boolean identitas = true;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                kkMod[i][j] = mod(kk[i][j]);
                if (kkMod[i][j] != (i == j ? 1 : 0)) {
                    identitas = false;
                }
            }
        }
        sb.append("LANGKAH 8 - Verifikasi: K x K^-1 harus sama dengan I (mod 26)\n\n");
        sb.append(sejajar("K x K^-1 = ", mat(k), "  x  ", mat(inv), "  =  ", mat(kk), "  (mod 26)  =  ", mat(kkMod)))
                .append('\n');
        sb.append(identitas ? "Terbukti: hasilnya matriks identitas I.\n" : "PERINGATAN: hasil bukan matriks identitas.\n");

        h.valid = true;
        h.invers = inv;
        h.langkah = sb.toString();
        return h;
    }

    public static String bersihkan(String teks) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < teks.length(); i++) {
            char c = Character.toUpperCase(teks.charAt(i));
            if (c >= 'A' && c <= 'Z') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static HasilProses enkripsi(String teks, int[][] k) {
        long det = determinan(k);
        int dm = mod(det);
        int g = gcd(dm, MOD);
        StringBuilder sb = new StringBuilder();
        sb.append("PEMERIKSAAN KUNCI (memakai determinan)\n");
        sb.append("det(K) = ").append(det).append(",  det(K) mod 26 = ").append(dm).append(",  gcd(").append(dm)
                .append(", 26) = ").append(g).append('\n');
        if (g != 1) {
            throw new IllegalArgumentException("Kunci tidak valid: gcd(det(K) mod 26, 26) = " + g
                    + " (harus 1), jadi K tidak punya invers modulo 26 dan pesan tidak bisa didekripsi.");
        }
        sb.append("gcd = 1, kunci valid.\n\n");
        return prosesBlok(teks, k, true, sb);
    }

    public static HasilProses dekripsi(String teks, int[][] k) {
        HasilInvers a = analisisKunci(k);
        if (!a.valid) {
            throw new IllegalArgumentException("Kunci tidak valid: gcd(det(K) mod 26, 26) = " + a.gcd
                    + " (harus 1), jadi K tidak punya invers modulo 26.");
        }
        StringBuilder sb = new StringBuilder(a.langkah).append('\n');
        return prosesBlok(teks, a.invers, false, sb);
    }

    private static HasilProses prosesBlok(String teks, int[][] m, boolean enkripsi, StringBuilder sb) {
        int n = m.length;
        String bersih = bersihkan(teks);
        if (bersih.isEmpty()) {
            throw new IllegalArgumentException("Teks kosong atau tidak berisi huruf A-Z.");
        }
        String masuk = enkripsi ? "P" : "C";
        sb.append(enkripsi ? "PROSES ENKRIPSI  (C = K x P mod 26)" : "PROSES DEKRIPSI  (P = K^-1 x C mod 26)")
                .append('\n');
        sb.append("Nilai huruf: A=0, B=1, C=2, ..., Z=25\n");
        sb.append("Teks setelah dibersihkan (hanya huruf A-Z): ").append(bersih).append('\n');
        if (bersih.length() % n != 0) {
            if (!enkripsi) {
                throw new IllegalArgumentException("Panjang ciphertext (" + bersih.length()
                        + " huruf) harus kelipatan " + n + " (ukuran kunci).");
            }
            int tambah = n - bersih.length() % n;
            StringBuilder pad = new StringBuilder(bersih);
            for (int i = 0; i < tambah; i++) {
                pad.append('X');
            }
            bersih = pad.toString();
            sb.append("Ditambah padding 'X' sebanyak ").append(tambah).append(" huruf: ").append(bersih).append('\n');
        }
        sb.append("Dipecah menjadi blok berisi ").append(n).append(" huruf\n\n");

        StringBuilder hasil = new StringBuilder();
        int jumlah = bersih.length() / n;
        for (int b = 0; b < jumlah; b++) {
            String blok = bersih.substring(b * n, b * n + n);
            int[] v = new int[n];
            for (int i = 0; i < n; i++) {
                v[i] = blok.charAt(i) - 'A';
            }
            long[] mentah = new long[n];
            int[] res = new int[n];
            StringBuilder huruf = new StringBuilder();
            for (int i = 0; i < n; i++) {
                long s = 0;
                for (int j = 0; j < n; j++) {
                    s += (long) m[i][j] * v[j];
                }
                mentah[i] = s;
                res[i] = mod(s);
                huruf.append((char) ('A' + res[i]));
            }
            hasil.append(huruf);
            sb.append("Blok ").append(b + 1).append(": \"").append(blok).append("\"  ->  ").append(masuk)
                    .append(" = ").append(daftar(v)).append('\n');
            sb.append(sejajar(mat(m), "  x  ", vektor(v), "  =  ", vektor(mentah), "  (mod 26)  =  ", vektor(res),
                    "  ->  \"" + huruf + "\""));
            for (int i = 0; i < n; i++) {
                sb.append("  baris ").append(i + 1).append(": ");
                for (int j = 0; j < n; j++) {
                    if (j > 0) {
                        sb.append(" + ");
                    }
                    sb.append(m[i][j]).append("*").append(v[j]);
                }
                sb.append(" = ").append(mentah[i]).append("  ->  ").append(mentah[i]).append(" mod 26 = ")
                        .append(res[i]).append(" = ").append(huruf.charAt(i)).append('\n');
            }
            sb.append('\n');
        }
        sb.append(enkripsi ? "Hasil enkripsi (ciphertext): " : "Hasil dekripsi (plaintext): ").append(hasil)
                .append('\n');

        HasilProses hp = new HasilProses();
        hp.hasil = hasil.toString();
        hp.langkah = sb.toString();
        return hp;
    }

    private static String rumusMinor(int[][] sisa, long nilai) {
        if (sisa.length == 1) {
            return String.valueOf(nilai);
        }
        if (sisa.length == 2) {
            return "(" + sisa[0][0] + ")(" + sisa[1][1] + ") - (" + sisa[0][1] + ")(" + sisa[1][0] + ") = " + nilai;
        }
        return "det(matriks " + sisa.length + "x" + sisa.length + ") = " + nilai;
    }

    private static String kurung(long v) {
        return v < 0 ? "(" + v + ")" : String.valueOf(v);
    }

    private static String daftar(int[] v) {
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < v.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(v[i]);
        }
        return sb.append(")").toString();
    }

    private static String[] mat(long[][] m) {
        int w = 1;
        for (long[] baris : m) {
            for (long v : baris) {
                w = Math.max(w, String.valueOf(v).length());
            }
        }
        String[] out = new String[m.length];
        for (int i = 0; i < m.length; i++) {
            StringBuilder sb = new StringBuilder("| ");
            for (int j = 0; j < m[i].length; j++) {
                if (j > 0) {
                    sb.append("  ");
                }
                String s = String.valueOf(m[i][j]);
                sb.append(spasi(w - s.length())).append(s);
            }
            out[i] = sb.append(" |").toString();
        }
        return out;
    }

    private static String[] mat(int[][] m) {
        long[][] t = new long[m.length][];
        for (int i = 0; i < m.length; i++) {
            t[i] = new long[m[i].length];
            for (int j = 0; j < m[i].length; j++) {
                t[i][j] = m[i][j];
            }
        }
        return mat(t);
    }

    private static String[] vektor(int[] v) {
        long[][] t = new long[v.length][1];
        for (int i = 0; i < v.length; i++) {
            t[i][0] = v[i];
        }
        return mat(t);
    }

    private static String[] vektor(long[] v) {
        long[][] t = new long[v.length][1];
        for (int i = 0; i < v.length; i++) {
            t[i][0] = v[i];
        }
        return mat(t);
    }

    private static String sejajar(Object... bagian) {
        int tinggi = 1;
        for (Object o : bagian) {
            if (o instanceof String[]) {
                tinggi = Math.max(tinggi, ((String[]) o).length);
            }
        }
        int tengah = tinggi / 2;
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < tinggi; r++) {
            StringBuilder baris = new StringBuilder();
            for (Object o : bagian) {
                if (o instanceof String[]) {
                    String[] m = (String[]) o;
                    baris.append(r < m.length ? m[r] : spasi(m[0].length()));
                } else {
                    String s = (String) o;
                    baris.append(r == tengah ? s : spasi(s.length()));
                }
            }
            sb.append(rtrim(baris.toString())).append('\n');
        }
        return sb.toString();
    }

    private static String spasi(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private static String rtrim(String s) {
        int e = s.length();
        while (e > 0 && s.charAt(e - 1) == ' ') {
            e--;
        }
        return s.substring(0, e);
    }
}
