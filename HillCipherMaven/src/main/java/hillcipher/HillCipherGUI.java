package hillcipher;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class HillCipherGUI extends JFrame {

    private static final int[][] CONTOH_2 = {{3, 3}, {2, 5}};
    private static final int[][] CONTOH_3 = {{6, 24, 1}, {13, 16, 10}, {20, 17, 15}};
    private static final String[] UKURAN = {"2 x 2", "3 x 3"};

    private JComboBox<String> cbUkuran;
    private JPanel panelKunci;
    private JPanel panelInvers;
    private JTextField[][] fKunci;
    private JTextField[][] fInvers;
    private JLabel lblStatus;
    private JTextArea taInput;
    private JTextArea taHasil;
    private JTextArea taLangkah;
    private JCheckBox cbLangkah;

    private int n = 2;
    private String langkahTerakhir = "";

    public HillCipherGUI() {
        super("Hill Cipher - Penerapan Determinan dan Invers Matriks");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        susunTampilan();
        bangunGrid(2);
        isiContoh();
        setSize(1040, 780);
        setMinimumSize(new Dimension(900, 650));
        setLocationRelativeTo(null);
    }

    private void susunTampilan() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));

        JPanel barisUkuran = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        barisUkuran.add(new JLabel("Ukuran kunci:"));
        cbUkuran = new JComboBox<String>(UKURAN);
        cbUkuran.addActionListener(e -> {
            bangunGrid(cbUkuran.getSelectedIndex() + 2);
            isiContoh();
        });
        barisUkuran.add(cbUkuran);
        JButton btnContoh = new JButton("Isi contoh kunci");
        btnContoh.addActionListener(e -> isiContoh());
        barisUkuran.add(btnContoh);

        panelKunci = new JPanel();
        panelKunci.setBorder(BorderFactory.createTitledBorder("Matriks kunci K (bilangan bulat, dihitung mod 26)"));

        JPanel barisHitung = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JButton btnHitung = new JButton("Hitung det(K) dan K^-1");
        btnHitung.addActionListener(e -> aksiHitung());
        barisHitung.add(btnHitung);

        lblStatus = new JLabel(" ");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(2, 8, 6, 8));

        panelInvers = new JPanel();
        panelInvers.setBorder(BorderFactory.createTitledBorder("Invers kunci K^-1 (mod 26)"));

        for (JPanel p : new JPanel[] {barisUkuran, panelKunci, barisHitung, panelInvers}) {
            p.setAlignmentX(LEFT_ALIGNMENT);
            kiri.add(p);
        }
        lblStatus.setAlignmentX(LEFT_ALIGNMENT);
        kiri.add(lblStatus, 3);

        taInput = new JTextArea(4, 28);
        taInput.setLineWrap(true);
        taInput.setWrapStyleWord(true);
        taInput.setText("HELP");
        JPanel pInput = new JPanel(new BorderLayout());
        pInput.setBorder(BorderFactory.createTitledBorder("Teks masukan (hanya huruf A-Z yang diproses)"));
        pInput.add(new JScrollPane(taInput), BorderLayout.CENTER);

        taHasil = new JTextArea(4, 28);
        taHasil.setLineWrap(true);
        taHasil.setEditable(false);
        taHasil.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        JPanel pHasil = new JPanel(new BorderLayout());
        pHasil.setBorder(BorderFactory.createTitledBorder("Hasil"));
        pHasil.add(new JScrollPane(taHasil), BorderLayout.CENTER);

        JPanel tengahKanan = new JPanel(new GridLayout(2, 1, 8, 8));
        tengahKanan.add(pInput);
        tengahKanan.add(pHasil);

        JButton btnEnkripsi = new JButton("Enkripsi");
        btnEnkripsi.addActionListener(e -> jalankan(true));
        JButton btnDekripsi = new JButton("Dekripsi");
        btnDekripsi.addActionListener(e -> jalankan(false));
        JButton btnPindah = new JButton("Hasil jadi masukan");
        btnPindah.addActionListener(e -> {
            taInput.setText(taHasil.getText());
            taHasil.setText("");
        });
        JButton btnReset = new JButton("Reset");
        btnReset.addActionListener(e -> reset());
        cbLangkah = new JCheckBox("Tampilkan langkah", true);
        cbLangkah.addActionListener(e -> tampilkanLangkah());

        JPanel barisTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        barisTombol.add(btnEnkripsi);
        barisTombol.add(btnDekripsi);
        barisTombol.add(btnPindah);
        barisTombol.add(btnReset);
        barisTombol.add(cbLangkah);

        JPanel kanan = new JPanel(new BorderLayout(0, 6));
        kanan.add(tengahKanan, BorderLayout.CENTER);
        kanan.add(barisTombol, BorderLayout.SOUTH);

        JPanel atas = new JPanel(new GridLayout(1, 2, 12, 0));
        atas.add(kiri);
        atas.add(kanan);
        atas.setPreferredSize(new Dimension(900, 330));

        taLangkah = new JTextArea();
        taLangkah.setEditable(false);
        taLangkah.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        taLangkah.setText("Isi matriks kunci, lalu klik \"Hitung det(K) dan K^-1\", \"Enkripsi\", atau \"Dekripsi\".");
        JPanel pLangkah = new JPanel(new BorderLayout());
        pLangkah.setBorder(BorderFactory.createTitledBorder("Langkah pengerjaan"));
        pLangkah.add(new JScrollPane(taLangkah), BorderLayout.CENTER);

        root.add(atas, BorderLayout.NORTH);
        root.add(pLangkah, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void bangunGrid(int size) {
        n = size;
        fKunci = new JTextField[n][n];
        fInvers = new JTextField[n][n];
        panelKunci.removeAll();
        panelInvers.removeAll();
        panelKunci.setLayout(new GridLayout(n, n, 4, 4));
        panelInvers.setLayout(new GridLayout(n, n, 4, 4));
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                fKunci[i][j] = buatSel(true);
                fInvers[i][j] = buatSel(false);
                panelKunci.add(fKunci[i][j]);
                panelInvers.add(fInvers[i][j]);
            }
        }
        lblStatus.setText(" ");
        panelKunci.revalidate();
        panelKunci.repaint();
        panelInvers.revalidate();
        panelInvers.repaint();
    }

    private JTextField buatSel(boolean bisaDiedit) {
        JTextField f = new JTextField(4);
        f.setHorizontalAlignment(SwingConstants.CENTER);
        f.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        f.setEditable(bisaDiedit);
        if (!bisaDiedit) {
            f.setBackground(new Color(238, 238, 238));
        }
        return f;
    }

    private void isiContoh() {
        int[][] c = (n == 2) ? CONTOH_2 : CONTOH_3;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                fKunci[i][j].setText(String.valueOf(c[i][j]));
                fInvers[i][j].setText("");
            }
        }
        lblStatus.setText(" ");
    }

    private void reset() {
        taInput.setText("");
        taHasil.setText("");
        langkahTerakhir = "";
        taLangkah.setText("");
        isiContoh();
    }

    private void aksiHitung() {
        int[][] k = bacaKunci();
        if (k == null) {
            return;
        }
        HillCipher.HasilInvers h = HillCipher.analisisKunci(k);
        tampilkanInvers(h);
        langkahTerakhir = h.langkah;
        tampilkanLangkah();
    }

    private void jalankan(boolean enkripsi) {
        int[][] k = bacaKunci();
        if (k == null) {
            return;
        }
        HillCipher.HasilInvers h = HillCipher.analisisKunci(k);
        tampilkanInvers(h);
        if (!h.valid) {
            langkahTerakhir = h.langkah;
            tampilkanLangkah();
            peringatan("Kunci tidak valid: det(K) mod 26 = " + h.detMod + ", gcd(" + h.detMod + ", 26) = " + h.gcd
                    + " (harus 1).\nK tidak punya invers modulo 26, silakan ganti kunci.");
            return;
        }
        try {
            HillCipher.HasilProses hp = enkripsi
                    ? HillCipher.enkripsi(taInput.getText(), k)
                    : HillCipher.dekripsi(taInput.getText(), k);
            taHasil.setText(hp.hasil);
            langkahTerakhir = hp.langkah;
            tampilkanLangkah();
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
        }
    }

    private void tampilkanLangkah() {
        if (langkahTerakhir.isEmpty()) {
            return;
        }
        taLangkah.setText(cbLangkah.isSelected() ? langkahTerakhir
                : "Langkah disembunyikan. Centang \"Tampilkan langkah\" untuk melihatnya.");
        taLangkah.setCaretPosition(0);
    }

    private void tampilkanInvers(HillCipher.HasilInvers h) {
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                fInvers[i][j].setText(h.valid ? String.valueOf(h.invers[i][j]) : "-");
            }
        }
        String info = "det(K) = " + h.det + ",  det(K) mod 26 = " + h.detMod + ",  gcd(" + h.detMod + ", 26) = " + h.gcd;
        if (h.valid) {
            lblStatus.setForeground(new Color(0, 110, 0));
            lblStatus.setText("<html>" + info + "  =>  <b>kunci VALID</b></html>");
        } else {
            lblStatus.setForeground(new Color(180, 0, 0));
            lblStatus.setText("<html>" + info + "  =>  <b>kunci TIDAK valid</b></html>");
        }
    }

    private int[][] bacaKunci() {
        int[][] k = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                String s = fKunci[i][j].getText().trim();
                try {
                    k[i][j] = HillCipher.mod(Long.parseLong(s));
                } catch (NumberFormatException ex) {
                    peringatan("Isian matriks kunci baris " + (i + 1) + ", kolom " + (j + 1)
                            + " harus bilangan bulat (sekarang: \"" + s + "\").");
                    fKunci[i][j].requestFocus();
                    return null;
                }
            }
        }
        return k;
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }
}
