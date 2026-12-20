package id.umk.siperpus.dao;

import java.sql.SQLException;
import java.util.List;

/** Interface umum untuk operasi CRUD. Dipakai ulang oleh AnggotaDao dan KoleksiDao. */
public interface Dao<T> {
    void simpan(T data) throws SQLException;

    void ubah(T data) throws SQLException;

    void hapus(String id) throws SQLException;

    List<T> cariSemua() throws SQLException;
}
