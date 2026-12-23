package ui;

import dao.TugasDAO;
import model.Tugas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private static final int SIMULASI_DELAY_MS = 700;

    private final TugasDAO dao = new TugasDAO();

    private final JTextField txtNama = new JTextField(22);
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnSelesai = new JButton("Tandai Selesai");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JLabel lblStatus = new JLabel("Ready");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama Tugas", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    @FunctionalInterface
    private interface DbAction {
        List<Tugas> jalankan() throws Exception;
    }

    public MainFrame() {
        super("Aplikasi CRUD Daftar Tugas - Thread & Database");
        susunTampilan();
        pasangEventListener();

        jalankanDiThread("Loading...", "Data loaded", () -> {
            dao.buatTabelJikaBelumAda();
            return dao.getAll();
        });
    }

    private void susunTampilan() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(640, 430);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel panelInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelInput.setBorder(BorderFactory.createTitledBorder("Input Tugas"));
        panelInput.add(new JLabel("Nama tugas:"));
        panelInput.add(txtNama);
        panelInput.add(btnTambah);
        panelInput.add(btnUbah);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);
        tabel.getColumnModel().getColumn(0).setMaxWidth(60);
        tabel.getColumnModel().getColumn(2).setMaxWidth(110);
        JScrollPane scroll = new JScrollPane(tabel);

        JPanel panelAksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelAksi.add(btnSelesai);
        panelAksi.add(btnHapus);
        panelAksi.add(btnRefresh);

        lblStatus.setFont(lblStatus.getFont().deriveFont(Font.BOLD));
        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        panelBawah.add(panelAksi, BorderLayout.WEST);
        panelBawah.add(lblStatus, BorderLayout.EAST);

        JPanel isi = new JPanel(new BorderLayout(8, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        isi.add(panelInput, BorderLayout.NORTH);
        isi.add(scroll, BorderLayout.CENTER);

        add(isi, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);
    }

    private void pasangEventListener() {
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && baris >= 0) {
                txtNama.setText(model.getValueAt(baris, 1).toString());
            }
        });

        btnTambah.addActionListener(e -> aksiTambah());
        txtNama.addActionListener(e -> aksiTambah());

        btnUbah.addActionListener(e -> {
            int id = idTerpilih();
            String namaBaru = txtNama.getText().trim();
            if (id < 0 || namaBaru.isEmpty()) {
                peringatan("Pilih tugas pada tabel dan isi nama baru terlebih dahulu.");
                return;
            }
            jalankanDiThread("Saving...", "Data updated", () -> {
                dao.updateNama(id, namaBaru);
                return dao.getAll();
            });
        });

        btnSelesai.addActionListener(e -> {
            int id = idTerpilih();
            if (id < 0) {
                peringatan("Pilih tugas pada tabel terlebih dahulu.");
                return;
            }
            jalankanDiThread("Saving...", "Marked as done", () -> {
                dao.tandaiSelesai(id);
                return dao.getAll();
            });
        });

        btnHapus.addActionListener(e -> {
            int id = idTerpilih();
            if (id < 0) {
                peringatan("Pilih tugas pada tabel terlebih dahulu.");
                return;
            }
            int pilihan = JOptionPane.showConfirmDialog(this,
                    "Yakin ingin menghapus tugas ini?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION);
            if (pilihan != JOptionPane.YES_OPTION) {
                return;
            }
            jalankanDiThread("Deleting...", "Data deleted", () -> {
                dao.delete(id);
                return dao.getAll();
            });
        });

        btnRefresh.addActionListener(e ->
                jalankanDiThread("Loading...", "Data loaded", dao::getAll));
    }

    private void aksiTambah() {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            peringatan("Nama tugas tidak boleh kosong.");
            return;
        }
        txtNama.setText("");
        jalankanDiThread("Saving...", "Data saved", () -> {
            dao.insert(nama);
            return dao.getAll();
        });
    }

    private void jalankanDiThread(String pesanProses, String pesanSukses, DbAction aksi) {
        aturSibuk(true, pesanProses);

        Thread threadDb = new Thread(() -> {
            try {
                if (SIMULASI_DELAY_MS > 0) {
                    Thread.sleep(SIMULASI_DELAY_MS);
                }
                List<Tugas> hasil = aksi.jalankan();

                SwingUtilities.invokeLater(() -> {
                    tampilkanData(hasil);
                    aturSibuk(false, pesanSukses);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    aturSibuk(false, "Failed");
                    JOptionPane.showMessageDialog(this,
                            "Terjadi kesalahan database:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "db-thread");
        threadDb.start();
    }

    private void aturSibuk(boolean sibuk, String pesan) {
        btnTambah.setEnabled(!sibuk);
        btnUbah.setEnabled(!sibuk);
        btnSelesai.setEnabled(!sibuk);
        btnHapus.setEnabled(!sibuk);
        btnRefresh.setEnabled(!sibuk);
        txtNama.setEnabled(!sibuk);
        lblStatus.setText(pesan);
    }

    private void tampilkanData(List<Tugas> daftar) {
        model.setRowCount(0);
        for (Tugas t : daftar) {
            model.addRow(new Object[]{
                    t.getId(), t.getNama(), t.isSelesai() ? "Selesai" : "Belum"});
        }
    }

    private int idTerpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? -1 : (int) model.getValueAt(baris, 0);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }
}
