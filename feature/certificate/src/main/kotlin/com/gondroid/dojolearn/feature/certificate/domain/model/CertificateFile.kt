package com.gondroid.dojolearn.feature.certificate.domain.model

data class CertificateFile(
    val id: Int,
    val name: String,
    val hash: String,
    val courseId: Int,
    val number: String,
    val year: Int,
    val fileName: String,
)
