package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.KasirDatabase
import com.example.data.local.LocalPosExtrasStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KasirDatabaseMigrationTest {

    private fun openMigratedDb(context: Context, dbFile: File): KasirDatabase {
        return Room.databaseBuilder(
            context,
            KasirDatabase::class.java,
            dbFile.absolutePath
        ).addMigrations(
            KasirDatabase.MIGRATION_1_2,
            KasirDatabase.MIGRATION_2_3,
            KasirDatabase.MIGRATION_3_4,
            KasirDatabase.MIGRATION_4_5,
            KasirDatabase.MIGRATION_5_6,
            KasirDatabase.MIGRATION_6_7,
            KasirDatabase.MIGRATION_7_8,
            KasirDatabase.MIGRATION_8_9,
            KasirDatabase.MIGRATION_9_10,
            KasirDatabase.MIGRATION_10_11,
            KasirDatabase.MIGRATION_11_12,
            KasirDatabase.MIGRATION_12_13,
            KasirDatabase.MIGRATION_13_14
        ).allowMainThreadQueries().build()
    }

    private fun createBaseTablesUpToV11(sqlite: SQLiteDatabase) {
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `users` (
                `id` TEXT NOT NULL,
                `nama` TEXT NOT NULL,
                `username` TEXT NOT NULL,
                `password` TEXT NOT NULL,
                `role` TEXT NOT NULL,
                `email` TEXT NOT NULL,
                `fotoUrl` TEXT NOT NULL,
                `noTelepon` TEXT NOT NULL DEFAULT '',
                `tokenKasir` TEXT NOT NULL DEFAULT '',
                `statusAkun` TEXT NOT NULL DEFAULT 'ACTIVE',
                `activeDevicePhone` TEXT NOT NULL DEFAULT '',
                `sessionToken` TEXT NOT NULL DEFAULT '',
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `customers` (
                `id` TEXT NOT NULL,
                `nama` TEXT NOT NULL,
                `noTelepon` TEXT NOT NULL DEFAULT '',
                `alamat` TEXT NOT NULL DEFAULT '',
                `catatan` TEXT NOT NULL DEFAULT '',
                `totalTransaksi` INTEGER NOT NULL DEFAULT 0,
                `totalBelanja` INTEGER NOT NULL DEFAULT 0,
                `totalHutang` INTEGER NOT NULL DEFAULT 0,
                `loyaltyPoints` INTEGER NOT NULL DEFAULT 0,
                `creditBalance` INTEGER NOT NULL DEFAULT 0,
                `tierOverride` TEXT NOT NULL DEFAULT '',
                `updatedAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_customers_nama` ON `customers` (`nama`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_customers_noTelepon` ON `customers` (`noTelepon`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `products` (
                `id` TEXT NOT NULL,
                `kodeBarcode` TEXT NOT NULL,
                `namaProduk` TEXT NOT NULL,
                `kategori` TEXT NOT NULL,
                `hargaBeli` INTEGER NOT NULL,
                `hargaJual` INTEGER NOT NULL,
                `stok` INTEGER NOT NULL,
                `satuan` TEXT NOT NULL,
                `fotoUrl` TEXT NOT NULL,
                `expiredDate` TEXT NOT NULL DEFAULT '',
                `updatedAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_products_kodeBarcode` ON `products` (`kodeBarcode`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_products_kategori` ON `products` (`kategori`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transactions` (
                `idTransaksi` TEXT NOT NULL,
                `tanggal` TEXT NOT NULL,
                `waktu` TEXT NOT NULL,
                `kasir` TEXT NOT NULL,
                `metodePesanan` TEXT NOT NULL,
                `metodeBayar` TEXT NOT NULL,
                `totalHarga` INTEGER NOT NULL,
                `bayar` INTEGER NOT NULL,
                `kembalian` INTEGER NOT NULL,
                `status` TEXT NOT NULL,
                `detailItemJson` TEXT NOT NULL,
                `customerId` TEXT,
                `updatedAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`idTransaksi`),
                FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_tanggal` ON `transactions` (`tanggal`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_status` ON `transactions` (`status`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_customerId` ON `transactions` (`customerId`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transaction_items` (
                `itemId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `transactionId` TEXT NOT NULL,
                `productId` TEXT NOT NULL,
                `kodeBarcode` TEXT NOT NULL,
                `namaProduk` TEXT NOT NULL,
                `hargaJual` INTEGER NOT NULL,
                `qty` INTEGER NOT NULL,
                `satuan` TEXT NOT NULL,
                `subtotal` INTEGER NOT NULL,
                FOREIGN KEY(`transactionId`) REFERENCES `transactions`(`idTransaksi`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_items_transactionId` ON `transaction_items` (`transactionId`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_items_productId` ON `transaction_items` (`productId`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `cash_flows` (
                `idKas` TEXT NOT NULL,
                `tanggal` TEXT NOT NULL,
                `waktu` TEXT NOT NULL,
                `jenisTransaksi` TEXT NOT NULL,
                `metode` TEXT NOT NULL,
                `nominal` INTEGER NOT NULL,
                `keterangan` TEXT NOT NULL,
                `inputOleh` TEXT NOT NULL,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`idKas`)
            )
            """.trimIndent()
        )
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `store_settings` (
                `id` INTEGER NOT NULL,
                `namaWarung` TEXT NOT NULL,
                `alamat` TEXT NOT NULL,
                `noTelepon` TEXT NOT NULL,
                `catatanStruk` TEXT NOT NULL,
                `logoUrl` TEXT NOT NULL,
                `printerModul` TEXT NOT NULL,
                `printerTipe` TEXT NOT NULL,
                `kertasUkuran` TEXT NOT NULL,
                `tampilAlamat` INTEGER NOT NULL,
                `tampilTelp` INTEGER NOT NULL,
                `serviceFeeEnabled` INTEGER NOT NULL DEFAULT 0,
                `serviceFeeName` TEXT NOT NULL DEFAULT 'Biaya Layanan',
                `serviceFeeType` TEXT NOT NULL DEFAULT 'NOMINAL',
                `serviceFeeValue` INTEGER NOT NULL DEFAULT 0,
                `taxEnabled` INTEGER NOT NULL DEFAULT 0,
                `taxName` TEXT NOT NULL DEFAULT 'Pajak',
                `taxPercent` REAL NOT NULL DEFAULT 0.0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `suppliers` (
                `id` TEXT NOT NULL,
                `nama` TEXT NOT NULL,
                `kontak` TEXT NOT NULL DEFAULT '',
                `noTelepon` TEXT NOT NULL DEFAULT '',
                `alamat` TEXT NOT NULL DEFAULT '',
                `kategoriPasokan` TEXT NOT NULL DEFAULT '',
                `catatan` TEXT NOT NULL DEFAULT '',
                `updatedAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_suppliers_nama` ON `suppliers` (`nama`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `stock_movements` (
                `id` TEXT NOT NULL,
                `productId` TEXT NOT NULL,
                `namaProduk` TEXT NOT NULL,
                `jenis` TEXT NOT NULL,
                `qtyPerubahan` INTEGER NOT NULL,
                `stokSebelum` INTEGER NOT NULL,
                `stokSesudah` INTEGER NOT NULL,
                `hargaSatuan` INTEGER NOT NULL DEFAULT 0,
                `supplierId` TEXT NOT NULL DEFAULT '',
                `supplierNama` TEXT NOT NULL DEFAULT '',
                `noReferensi` TEXT NOT NULL DEFAULT '',
                `catatan` TEXT NOT NULL DEFAULT '',
                `tanggal` TEXT NOT NULL,
                `waktu` TEXT NOT NULL,
                `petugas` TEXT NOT NULL,
                `updatedAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_productId` ON `stock_movements` (`productId`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_tanggal` ON `stock_movements` (`tanggal`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_jenis` ON `stock_movements` (`jenis`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `stock_opname` (
                `id` TEXT NOT NULL,
                `tanggal` TEXT NOT NULL,
                `waktu` TEXT NOT NULL,
                `productId` TEXT NOT NULL,
                `namaProduk` TEXT NOT NULL,
                `stokSistem` INTEGER NOT NULL,
                `stokFisik` INTEGER NOT NULL,
                `selisih` INTEGER NOT NULL,
                `nilaiSelisih` INTEGER NOT NULL,
                `catatan` TEXT NOT NULL DEFAULT '',
                `petugas` TEXT NOT NULL DEFAULT '',
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_opname_productId` ON `stock_opname` (`productId`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_opname_tanggal` ON `stock_opname` (`tanggal`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `product_discounts` (
                `productId` TEXT NOT NULL,
                `productName` TEXT NOT NULL,
                `discountType` TEXT NOT NULL DEFAULT 'PERCENT',
                `discountValue` INTEGER NOT NULL DEFAULT 0,
                `active` INTEGER NOT NULL DEFAULT 1,
                `updatedAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`productId`)
            )
            """.trimIndent()
        )
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `activity_logs` (
                `id` TEXT NOT NULL,
                `userId` TEXT NOT NULL,
                `userName` TEXT NOT NULL,
                `userRole` TEXT NOT NULL,
                `category` TEXT NOT NULL,
                `actionTitle` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `tanggal` TEXT NOT NULL,
                `waktu` TEXT NOT NULL,
                `createdAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_logs_tanggal` ON `activity_logs` (`tanggal`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_logs_userRole` ON `activity_logs` (`userRole`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_logs_category` ON `activity_logs` (`category`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `tutup_kasir` (
                `id` TEXT NOT NULL,
                `tanggal` TEXT NOT NULL,
                `waktu` TEXT NOT NULL,
                `kasir` TEXT NOT NULL,
                `modalAwal` INTEGER NOT NULL DEFAULT 0,
                `penjualanTunai` INTEGER NOT NULL DEFAULT 0,
                `penjualanNonTunai` INTEGER NOT NULL DEFAULT 0,
                `kasMasukTunai` INTEGER NOT NULL DEFAULT 0,
                `kasKeluarTunai` INTEGER NOT NULL DEFAULT 0,
                `kasSeharusnya` INTEGER NOT NULL DEFAULT 0,
                `kasFisik` INTEGER NOT NULL DEFAULT 0,
                `selisih` INTEGER NOT NULL DEFAULT 0,
                `totalTransaksi` INTEGER NOT NULL DEFAULT 0,
                `catatan` TEXT NOT NULL DEFAULT '',
                `createdAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_tutup_kasir_tanggal` ON `tutup_kasir` (`tanggal`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `promo_vouchers` (
                `id` TEXT NOT NULL,
                `code` TEXT NOT NULL,
                `name` TEXT NOT NULL,
                `discountType` TEXT NOT NULL DEFAULT 'PERCENT',
                `discountValue` INTEGER NOT NULL DEFAULT 0,
                `minPurchase` INTEGER NOT NULL DEFAULT 0,
                `maxDiscount` INTEGER NOT NULL DEFAULT 0,
                `quota` INTEGER NOT NULL DEFAULT 0,
                `usedCount` INTEGER NOT NULL DEFAULT 0,
                `expiryDate` TEXT NOT NULL DEFAULT '',
                `minTier` TEXT NOT NULL DEFAULT 'REGULER',
                `active` INTEGER NOT NULL DEFAULT 1,
                `updatedAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_promo_vouchers_code` ON `promo_vouchers` (`code`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `sales_returns` (
                `id` TEXT NOT NULL,
                `transactionId` TEXT NOT NULL,
                `customerId` TEXT,
                `customerName` TEXT NOT NULL DEFAULT '',
                `customerPhone` TEXT NOT NULL DEFAULT '',
                `tanggal` TEXT NOT NULL,
                `waktu` TEXT NOT NULL,
                `kasir` TEXT NOT NULL,
                `resolutionMode` TEXT NOT NULL DEFAULT 'REFUND_CASH',
                `paymentMethod` TEXT NOT NULL DEFAULT 'Tunai',
                `alasan` TEXT NOT NULL DEFAULT '',
                `catatan` TEXT NOT NULL DEFAULT '',
                `returnedItemsJson` TEXT NOT NULL DEFAULT '[]',
                `exchangeItemsJson` TEXT NOT NULL DEFAULT '[]',
                `totalReturnValue` INTEGER NOT NULL DEFAULT 0,
                `totalExchangeValue` INTEGER NOT NULL DEFAULT 0,
                `netAdjustmentAmount` INTEGER NOT NULL DEFAULT 0,
                `stockRestoredCount` INTEGER NOT NULL DEFAULT 0,
                `createdAtMs` INTEGER NOT NULL DEFAULT 0,
                `updatedAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_sales_returns_transactionId` ON `sales_returns` (`transactionId`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_sales_returns_tanggal` ON `sales_returns` (`tanggal`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `custom_items_history` (
                `id` TEXT NOT NULL,
                `namaProduk` TEXT NOT NULL,
                `satuan` TEXT NOT NULL DEFAULT 'pcs',
                `hargaTerakhir` INTEGER NOT NULL DEFAULT 0,
                `usageCount` INTEGER NOT NULL DEFAULT 1,
                `lastUsedAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_custom_items_history_namaProduk` ON `custom_items_history` (`namaProduk`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `cashier_devices` (
                `devicePhone` TEXT NOT NULL,
                `deviceLabel` TEXT NOT NULL DEFAULT '',
                `statusDevice` TEXT NOT NULL DEFAULT 'ACTIVE',
                `boundEmail` TEXT NOT NULL DEFAULT '',
                `boundAt` INTEGER NOT NULL DEFAULT 0,
                `lastSeen` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`devicePhone`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_cashier_devices_boundEmail` ON `cashier_devices` (`boundEmail`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `device_transfer_requests` (
                `id` TEXT NOT NULL,
                `cashierEmail` TEXT NOT NULL,
                `oldDevicePhone` TEXT NOT NULL DEFAULT '',
                `requestedDevicePhone` TEXT NOT NULL,
                `deviceLabel` TEXT NOT NULL DEFAULT '',
                `reason` TEXT NOT NULL DEFAULT '',
                `status` TEXT NOT NULL DEFAULT 'PENDING',
                `reviewedBy` TEXT NOT NULL DEFAULT '',
                `reviewedAt` INTEGER NOT NULL DEFAULT 0,
                `createdAtMs` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_device_transfer_requests_cashierEmail` ON `device_transfer_requests` (`cashierEmail`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_device_transfer_requests_status` ON `device_transfer_requests` (`status`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `cashier_device_audit_logs` (
                `id` TEXT NOT NULL,
                `eventType` TEXT NOT NULL,
                `cashierEmail` TEXT NOT NULL DEFAULT '',
                `devicePhone` TEXT NOT NULL DEFAULT '',
                `previousDevicePhone` TEXT NOT NULL DEFAULT '',
                `actor` TEXT NOT NULL DEFAULT '',
                `status` TEXT NOT NULL DEFAULT 'INFO',
                `detail` TEXT NOT NULL DEFAULT '',
                `createdAtMs` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_cashier_device_audit_logs_cashierEmail` ON `cashier_device_audit_logs` (`cashierEmail`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_cashier_device_audit_logs_devicePhone` ON `cashier_device_audit_logs` (`devicePhone`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_cashier_device_audit_logs_createdAtMs` ON `cashier_device_audit_logs` (`createdAtMs`)")
    }

    private fun createQueueV2TablesV12(sqlite: SQLiteDatabase, includeV13Cols: Boolean, includeExtraIndices: Boolean) {
        val extraColsSql = if (includeV13Cols) {
            ",\n                `courierName` TEXT NOT NULL DEFAULT '',\n                `shippingFee` INTEGER NOT NULL DEFAULT 0"
        } else {
            ""
        }
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `queue_orders` (
                `id` TEXT NOT NULL,
                `queueDate` TEXT NOT NULL,
                `queueSeq` INTEGER NOT NULL DEFAULT 0,
                `queueCode` TEXT NOT NULL DEFAULT '',
                `source` TEXT NOT NULL DEFAULT 'POS_CASHIER',
                `serviceMode` TEXT NOT NULL DEFAULT 'DINE_IN',
                `tableCode` TEXT NOT NULL DEFAULT '',
                `customerName` TEXT NOT NULL DEFAULT '',
                `customerWhatsapp` TEXT NOT NULL DEFAULT '',
                `customerNote` TEXT NOT NULL DEFAULT '',
                `paymentMethod` TEXT NOT NULL DEFAULT 'TUNAI',
                `paymentStatus` TEXT NOT NULL DEFAULT 'UNPAID',
                `orderStatus` TEXT NOT NULL DEFAULT 'MENUNGGU_VALIDASI',
                `grandTotal` INTEGER NOT NULL DEFAULT 0,
                `itemsJson` TEXT NOT NULL DEFAULT '[]',
                `rejectionReason` TEXT NOT NULL DEFAULT '',
                `isEdited` INTEGER NOT NULL DEFAULT 0,
                `isDeleted` INTEGER NOT NULL DEFAULT 0,
                `hasProof` INTEGER NOT NULL DEFAULT 0,
                `updatedAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0$extraColsSql,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_queue_orders_queueDate_queueSeq` ON `queue_orders` (`queueDate`, `queueSeq`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_queue_orders_orderStatus` ON `queue_orders` (`orderStatus`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_queue_orders_updatedAtMs` ON `queue_orders` (`updatedAtMs`)")
        if (includeExtraIndices) {
            sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_queue_orders_courierName` ON `queue_orders` (`courierName`)")
            sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_queue_orders_queueDate_orderStatus` ON `queue_orders` (`queueDate`, `orderStatus`)")
        }
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `notification_events_local` (
                `eventId` TEXT NOT NULL,
                `orderId` TEXT NOT NULL DEFAULT '',
                `eventType` TEXT NOT NULL DEFAULT 'NEW_ORDER',
                `title` TEXT NOT NULL DEFAULT '',
                `body` TEXT NOT NULL DEFAULT '',
                `createdAtMs` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`eventId`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_notification_events_local_orderId` ON `notification_events_local` (`orderId`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_notification_events_local_createdAtMs` ON `notification_events_local` (`createdAtMs`)")
        sqlite.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `reservations_local` (
                `id` TEXT NOT NULL,
                `tableCode` TEXT NOT NULL DEFAULT '',
                `reservedForMs` INTEGER NOT NULL DEFAULT 0,
                `guestCount` INTEGER NOT NULL DEFAULT 2,
                `customerName` TEXT NOT NULL DEFAULT '',
                `customerWhatsapp` TEXT NOT NULL DEFAULT '',
                `dpAmount` INTEGER NOT NULL DEFAULT 0,
                `dpMethod` TEXT NOT NULL DEFAULT 'TUNAI',
                `status` TEXT NOT NULL DEFAULT 'PENDING',
                `notes` TEXT NOT NULL DEFAULT '',
                `convertedOrderId` TEXT NOT NULL DEFAULT '',
                `updatedAtMs` INTEGER NOT NULL DEFAULT 0,
                `pendingSync` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_reservations_local_status_reservedForMs` ON `reservations_local` (`status`, `reservedForMs`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_reservations_local_tableCode` ON `reservations_local` (`tableCode`)")
    }

    @Test
    fun `migrate v11 to v14 succeeds without schema mismatch`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath("migration_test_v11.db").apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { sqlite ->
            createBaseTablesUpToV11(sqlite)
            sqlite.version = 11
        }
        val db = openMigratedDb(context, dbFile)
        try {
            assertTrue(db.queueV2Dao().getAllQueueOrdersOnce().isEmpty())
            assertEquals(14, db.openHelper.readableDatabase.version)
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun `migrate v12 to v14 preserves queue orders and matches schema`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath("migration_test_v12.db").apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { sqlite ->
            createBaseTablesUpToV11(sqlite)
            createQueueV2TablesV12(sqlite, includeV13Cols = false, includeExtraIndices = false)
            sqlite.execSQL(
                "INSERT INTO `queue_orders` (`id`, `queueDate`, `queueSeq`, `queueCode`, `customerName`, `grandTotal`) VALUES ('ord_1', '2026-12-27', 1, 'A001', 'Budi', 25000)"
            )
            sqlite.version = 12
        }
        val db = openMigratedDb(context, dbFile)
        try {
            val orders = db.queueV2Dao().getAllQueueOrdersOnce()
            assertEquals(1, orders.size)
            assertEquals("Budi", orders.first().customerName)
            assertEquals("", orders.first().courierName)
            assertEquals(0L, orders.first().shippingFee)
            assertEquals(14, db.openHelper.readableDatabase.version)
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun `migrate v13 fresh install without extra indices to v14 succeeds`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath("migration_test_v13_fresh.db").apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { sqlite ->
            createBaseTablesUpToV11(sqlite)
            createQueueV2TablesV12(sqlite, includeV13Cols = true, includeExtraIndices = false)
            sqlite.version = 13
        }
        val db = openMigratedDb(context, dbFile)
        try {
            assertEquals(14, db.openHelper.readableDatabase.version)
            assertTrue(db.queueV2Dao().getAllQueueOrdersOnce().isEmpty())
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun `migrate v13 with extra indices to v14 succeeds`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath("migration_test_v13_indexed.db").apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { sqlite ->
            createBaseTablesUpToV11(sqlite)
            createQueueV2TablesV12(sqlite, includeV13Cols = true, includeExtraIndices = true)
            sqlite.version = 13
        }
        val db = openMigratedDb(context, dbFile)
        try {
            assertEquals(14, db.openHelper.readableDatabase.version)
            assertTrue(db.queueV2Dao().getAllQueueOrdersOnce().isEmpty())
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun `legacy uploaded qris auto enables checkout preview unless explicitly disabled`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("kasir_ku_pos_extras_v1", Context.MODE_PRIVATE)

        // Legacy persisted JSON from old app: uploaded image exists, old default wrote show_qris_on_checkout=false without explicit flag
        prefs.edit().putString(
            "payment_qr_config_json",
            """{"qris_enabled":true,"show_qris_on_checkout":false,"qris_image_url":"https://mahika.mitraweb.it/kasirku/uploads/qris.webp"}"""
        ).commit()
        val migratedConfig = LocalPosExtrasStore.getPaymentQrConfig(context)
        assertTrue(migratedConfig.showQrisOnCheckout)
        assertFalse(migratedConfig.showQrisOnCheckoutExplicit)

        // User explicitly turns toggle OFF -> respected
        LocalPosExtrasStore.savePaymentQrConfig(
            context,
            migratedConfig.copy(showQrisOnCheckout = false, showQrisOnCheckoutExplicit = true)
        )
        val explicitOff = LocalPosExtrasStore.getPaymentQrConfig(context)
        assertFalse(explicitOff.showQrisOnCheckout)
        assertTrue(explicitOff.showQrisOnCheckoutExplicit)
    }
}
