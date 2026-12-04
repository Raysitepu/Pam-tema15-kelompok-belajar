package com.example.myfirstkmpapp.fakes

import com.example.myfirstkmpapp.data.local.DrafSesiForm
import com.example.myfirstkmpapp.data.local.PenyimpanDraf

class DrafUji(
    awal: DrafSesiForm? = null,
) : PenyimpanDraf {

    var drafSaatIni: DrafSesiForm? = awal
        private set
    var jumlahSimpan: Int = 0
        private set
    var jumlahHapus: Int = 0
        private set

    override suspend fun ambil(): DrafSesiForm? = drafSaatIni

    override suspend fun simpan(draf: DrafSesiForm) {
        jumlahSimpan++
        drafSaatIni = draf
    }

    override suspend fun hapus() {
        jumlahHapus++
        drafSaatIni = null
    }
}