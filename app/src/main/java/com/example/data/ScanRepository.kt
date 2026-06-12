package com.example.data

import kotlinx.coroutines.flow.Flow

class ScanRepository(private val scanRecordDao: ScanRecordDao) {

    val allScans: Flow<List<ScanRecord>> = scanRecordDao.getAllScans()

    suspend fun insertScan(record: ScanRecord): Long {
        return scanRecordDao.insertScan(record)
    }

    suspend fun deleteScanById(id: Int) {
        scanRecordDao.deleteScanById(id)
    }

    suspend fun clearAllScans() {
        scanRecordDao.clearAllScans()
    }
}
