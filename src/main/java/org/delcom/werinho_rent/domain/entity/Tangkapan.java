package org.delcom.werinho_rent.domain.entity;

import java.time.LocalDateTime;

/**
 * Entitas domain catatan tangkapan ikan di Danau Toba.
 * Berat disimpan dalam satuan gram (long) agar presisi dan bebas galat pembulatan.
 */
public record Tangkapan(
        int id,
        int userId,
        String jenisIkan,
        long beratGram,
        MetodeTangkap metode,
        String lokasi,
        String photoPath,
        LocalDateTime createdAt) {

    public Tangkapan withId(int newId) {
        return new Tangkapan(newId, userId, jenisIkan, beratGram, metode, lokasi, photoPath, createdAt);
    }

    public Tangkapan withPhotoPath(String newPhotoPath) {
        return new Tangkapan(id, userId, jenisIkan, beratGram, metode, lokasi, newPhotoPath, createdAt);
    }

    public Tangkapan withDetails(String newJenisIkan, long newBeratGram,
                                 MetodeTangkap newMetode, String newLokasi, String newPhotoPath) {
        return new Tangkapan(id, userId, newJenisIkan, newBeratGram, newMetode, newLokasi, newPhotoPath, createdAt);
    }
}
