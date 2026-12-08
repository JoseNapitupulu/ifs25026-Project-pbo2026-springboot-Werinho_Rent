package org.delcom.werinho_rent.domain.entity;

/**
 * Hasil ekstraksi AI dari cerita pemancing sebelum divalidasi dan disimpan.
 */
public record AiGeneratedTangkapan(
        String jenisIkan,
        long beratGram,
        MetodeTangkap metode,
        String lokasi) {
}
