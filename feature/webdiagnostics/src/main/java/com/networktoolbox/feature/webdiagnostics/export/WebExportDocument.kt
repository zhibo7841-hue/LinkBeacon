package com.networktoolbox.feature.webdiagnostics.export

import com.networktoolbox.core.network.tls.*
import com.networktoolbox.core.network.website.*
import com.networktoolbox.feature.webdiagnostics.domain.TlsCheckResult
import com.networktoolbox.feature.webdiagnostics.history.RestoredWebDiagnosticsHistory
import java.net.IDN
import java.net.URI
import java.time.Instant
import java.util.Locale

enum class WebExportFormat(val extension:String,val mimeType:String) {
    TXT("txt","text/plain"), MARKDOWN("md","text/markdown"), PDF("pdf","application/pdf")
}
sealed interface WebExportSource {
    val savedId:Long?
    val key:String
    val available:Boolean
    data class Tls(val result:TlsCheckResult,val observedAt:Long?,override val savedId:Long?=null):WebExportSource {
        override val key get()="tls:${savedId ?: "live"}:$observedAt"
        override val available get()=(result.normalizedTarget?.isNotBlank()==true || result.probeResult!=null) &&
            result.port in 1..65535 && result.totalDurationMs>=0
    }
    data class Website(val snapshot:WebsiteDiagnosticSnapshot,override val savedId:Long?=null):WebExportSource {
        override val key get()="web:${savedId ?: "live"}:${snapshot.endedAtEpochMs}"
        override val available get()=snapshot.schemaVersion==1 && snapshot.normalizedTarget?.port in 1..65535 &&
            snapshot.totalDurationMs>=0 && snapshot.endedAtEpochMs>=snapshot.startedAtEpochMs &&
            snapshot.outcome!=WebsiteDiagnosticOutcome.STOPPED
    }
    companion object {
        fun restored(value:RestoredWebDiagnosticsHistory,id:Long?)=when(value) {
            is RestoredWebDiagnosticsHistory.Tls -> Tls(value.result,value.completedAtEpochMs,id)
            is RestoredWebDiagnosticsHistory.Website -> Website(value.snapshot,id)
        }
    }
}
data class WebExportLine(val text:String,val heading:Boolean=false)
/** Contains only frozen, localized, allowlisted strings. No original snapshot or arbitrary metadata. */
data class WebExportDocument(val title:String,val lines:List<WebExportLine>,val language:WebExportLanguage) {
    constructor(title:String, lines:List<WebExportLine>, chinese:Boolean):
        this(title, lines, if(chinese) WebExportLanguage.CHINESE else WebExportLanguage.ENGLISH)
    fun text()=(listOf(title)+lines.map {it.text}).joinToString("\n")
    fun markdown()=(listOf("# "+escape(title))+lines.map { (if(it.heading) "## " else "")+escape(it.text) }).joinToString("\n")
    companion object {
        private fun escape(s:String)=buildString {
            s.forEach {c->if(c in "\\`*_{}[]<>#!|-=+~.") append('\\');append(c)}
        }
    }
}

/** No resolver, Engine, repository or Android dependencies. Policy v1 is intentionally conservative. */
enum class WebExportLanguage {
    ENGLISH, CHINESE, INDONESIAN, SPANISH, BRAZILIAN_PORTUGUESE;

    companion object {
        fun from(locale: Locale) = when (locale.language) {
            "zh" -> CHINESE
            "in", "id" -> INDONESIAN
            "es" -> SPANISH
            "pt" -> BRAZILIAN_PORTUGUESE
            else -> ENGLISH
        }
    }
}

object WebExportMapper {
    fun freeze(source:WebExportSource,chinese:Boolean,exportedAt:Long):WebExportDocument =
        freeze(source, if(chinese) WebExportLanguage.CHINESE else WebExportLanguage.ENGLISH, exportedAt)

    fun freeze(source:WebExportSource,language:WebExportLanguage,exportedAt:Long):WebExportDocument {
        require(source.available)
        val w=Words(language);val lines=mutableListOf<WebExportLine>()
        fun row(en:String,zh:String,id:String,es:String,pt:String,value:String?) {lines+=WebExportLine(w.t(en,zh,id,es,pt)+": "+(value ?: w.missing))}
        fun head(en:String,zh:String,id:String,es:String,pt:String) {lines+=WebExportLine(w.t(en,zh,id,es,pt),true)}
        fun number(v:Long?)=v?.takeIf {it>=0}?.let {"$it ms"}
        fun date(v:Long?)=v?.takeIf {it>0}?.let {runCatching {Instant.ofEpochMilli(it).toString()}.getOrNull()}
        fun tls(p:TlsProbeResult?) {
            head("TLS evidence","TLS 证据","Bukti TLS", "Datos TLS", "Evidências de TLS")
            if(p==null) {row("Measurement","检测","Pengukuran", "Medición", "Medição",w.unmeasured);return}
            row("TLS transport","TLS 检测路径","Jalur TLS", "Transporte TLS", "Transporte TLS",w.t("Direct app socket","应用直接 Socket","Socket langsung aplikasi", "Socket directo de la aplicación", "Socket direto do app"))
            row("TCP outcome","TCP 结果","Hasil TCP", "Resultado TCP", "Resultado TCP",p.connection.outcome?.let(w::code))
            row("TCP duration","TCP 耗时","Durasi TCP", "Duración TCP", "Duração do TCP",number(p.connection.durationMs))
            row("Connected address","连接地址","Alamat tersambung", "Dirección de conexión", "Endereço da conexão",w.redacted)
            row("Handshake","握手","Handshake", "Negociación", "Negociação",w.code(p.session.status))
            row("Handshake duration","握手耗时","Durasi handshake", "Duración de la negociación", "Duração da negociação",number(p.session.durationMs))
            row("TLS protocol","TLS 协议","Protokol TLS", "Protocolo TLS", "Protocolo TLS",safeToken(p.session.protocol,protocols,w.redacted))
            row("Cipher suite","密码套件","Cipher suite", "Conjunto de cifrado", "Conjunto de cifras",safeToken(p.session.cipherSuite,ciphers,w.redacted))
            row("ALPN","ALPN","ALPN", "ALPN", "ALPN",safeToken(p.session.applicationProtocol,setOf("h2","http/1.1","http/1.0"),w.redacted))
            row("Trust","证书信任","Kepercayaan", "Confianza", "Confiança",w.code(p.trustStatus));row("Hostname verification","域名校验","Verifikasi nama host", "Verificación del nombre de host", "Verificação do nome do host",w.code(p.hostnameStatus))
            row("Failure category","失败原因类别","Kategori kegagalan", "Categoría del fallo", "Categoria da falha",p.failureReason?.let(w::code))
            row("VPN","VPN","VPN", "VPN", "VPN",p.vpnActive?.let(w::yesNo))
            head("Presented certificates","服务器呈现的证书","Sertifikat yang disajikan", "Certificados presentados", "Certificados apresentados")
            row("Presented chain length","呈现的证书链长度","Panjang rantai yang disajikan", "Longitud de la cadena presentada", "Comprimento da cadeia apresentada",p.certificate.presentedChainLength.takeIf {it>=0}?.toString())
            row("Subject / issuer / SAN","主题 / 签发者 / SAN","Subjek / penerbit / SAN", "Sujeto / emisor / SAN", "Titular / emissor / SAN",w.redacted)
            val certificates=if(p.certificate.presentedChain.isNotEmpty()) p.certificate.presentedChain.take(16)
                else listOfNotNull(p.certificate.leaf)
            if(certificates.isEmpty()) row("Certificate","证书","Sertifikat", "Certificado", "Certificado",w.missing)
            certificates.forEachIndexed {i,c->
                row("Certificate ${i+1} validity","证书 ${i+1} 有效期状态","Masa berlaku sertifikat ${i+1}", "Vigencia del certificado ${i+1}", "Validade do certificado ${i+1}",w.code(c.validityStatus))
                row("Valid from","有效期开始","Berlaku sejak", "Válido desde", "Válido desde",date(c.validFromEpochMs));row("Valid until","有效期结束","Berlaku hingga", "Válido hasta", "Válido até",date(c.validUntilEpochMs))
                row("Self-signed observation","自签名观察","Pengamatan tanda tangan sendiri", "Indicios de certificado autofirmado", "Indícios de certificado autoassinado",w.yesNo(c.selfSigned))
            }
            if(p.certificate.presentedChain.size>16) row("Additional certificate details","其余证书详情","Detail sertifikat lainnya", "Detalles adicionales de certificados", "Detalhes adicionais dos certificados",w.redacted)
        }
        row("Source","来源","Sumber", "Origen", "Origem",if(source.savedId!=null) w.t("Saved schema-1 snapshot","已保存的 Schema 1 快照","Salinan tersimpan skema 1", "Copia guardada del esquema 1", "Registro salvo do esquema 1") else w.t("Completed live result","已完成的实时结果","Hasil pemeriksaan langsung yang selesai", "Resultado de la prueba en vivo completada", "Resultado do teste ao vivo concluído"))
        row("Exported at (UTC)","实际导出时间（UTC）","Waktu ekspor (UTC)", "Hora de exportación (UTC)", "Horário da exportação (UTC)",date(exportedAt))
        row("Redaction policy","脱敏策略","Kebijakan penyamaran", "Política de ocultación de datos", "Política de ocultação de dados","1")
        val title=when(source) {
            is WebExportSource.Tls -> {
                val r=source.result
                row("Observed completion (UTC)","原始完成时间（UTC）","Waktu selesai teramati (UTC)", "Fin observado (UTC)", "Término observado (UTC)",date(source.observedAt))
                row("Target","目标","Target", "Destino", "Destino",publicHost(r.normalizedTarget ?: r.probeResult?.normalizedServerName,w.redacted))
                row("Port","端口","Port", "Puerto", "Porta",r.port.takeIf {it in 1..65535}?.toString())
                row("Outcome","检测结果","Hasil", "Resultado", "Resultado",w.code(r.analysis.outcome));row("Total duration","总耗时","Durasi total", "Duración total", "Duração total",number(r.totalDurationMs))
                row("Failure category","失败原因类别","Kategori kegagalan", "Categoría del fallo", "Categoria da falha",r.failureReason?.let(w::code))
                tls(r.probeResult)
                head("Recorded findings","已记录的诊断项","Temuan tercatat", "Observaciones registradas", "Constatações registradas")
                r.analysis.findings.take(64).forEach {lines+=WebExportLine(w.code(it))}
                head("Recommendations","建议","Rekomendasi", "Recomendaciones", "Recomendações")
                r.analysis.recommendations.take(32).forEach {lines+=WebExportLine(w.code(it))}
                w.t("LinkBeacon SSL/TLS report","LinkBeacon SSL/TLS 检测报告","Laporan SSL/TLS LinkBeacon", "Informe SSL/TLS de LinkBeacon", "Relatório SSL/TLS do LinkBeacon")
            }
            is WebExportSource.Website -> {
                val s=source.snapshot
                row("Observed start (UTC)","原始开始时间（UTC）","Waktu mulai teramati (UTC)", "Inicio observado (UTC)", "Início observado (UTC)",date(s.startedAtEpochMs))
                row("Observed completion (UTC)","原始完成时间（UTC）","Waktu selesai teramati (UTC)", "Fin observado (UTC)", "Término observado (UTC)",date(s.endedAtEpochMs))
                row("Target","目标","Target", "Destino", "Destino",s.normalizedTarget?.let {safeUrl(it.executionUrl,w.redacted)} ?: w.missing)
                row("Port","端口","Port", "Puerto", "Porta",s.normalizedTarget?.port?.toString())
                row("Outcome","检测结果","Hasil", "Resultado", "Resultado",w.code(s.outcome));row("Total duration","总耗时","Durasi total", "Duración total", "Duração total",number(s.totalDurationMs))
                row("Target failure category","目标失败类别","Kategori kegagalan target", "Categoría de fallo del destino", "Categoria da falha do destino",s.targetFailure?.let(w::code))
                row("Session failure category","会话失败类别","Kategori kegagalan sesi", "Categoría de fallo de sesión", "Categoria da falha da sessão",s.sessionFailure?.let(w::code))
                row("VPN","VPN","VPN", "VPN", "VPN",s.networkContext.vpnActive?.let(w::yesNo))
                row("Local network / DNS / proxy identifiers","本地网络 / DNS / 代理标识","Pengenal jaringan lokal / DNS / proksi", "Identificadores de red local / DNS / proxy", "Identificadores de rede local / DNS / proxy",w.redacted)
                s.hops.take(16).forEachIndexed {i,h->
                    head("Request ${i+1}","请求 ${i+1}","Permintaan ${i+1}", "Solicitud ${i+1}", "Solicitação ${i+1}")
                    row("Target","目标","Target", "Destino", "Destino",safeUrl(h.target.executionUrl,w.redacted))
                    row("Port","端口","Port", "Puerto", "Porta",h.target.port.takeIf {it in 1..65535}?.toString())
                    row("HTTP planned transport","HTTP 计划路径","Jalur HTTP yang direncanakan", "Transporte HTTP previsto", "Transporte HTTP previsto",w.code(h.plannedHttpTransport))
                    row("Request duration","请求耗时","Durasi permintaan", "Duración de la solicitud", "Duração da solicitação",number(h.durationMs))
                    row("DNS outcome","DNS 结果","Hasil DNS", "Resultado DNS", "Resultado DNS",w.code(h.dns.status));row("DNS duration","DNS 耗时","Durasi DNS", "Duración DNS", "Duração do DNS",number(h.dns.durationMs))
                    row("DNS failure category","DNS 失败类别","Kategori kegagalan DNS", "Categoría de fallo DNS", "Categoria da falha de DNS",h.dns.failureReason?.let(w::code))
                    row("DNS candidate addresses","DNS 候选地址","Alamat kandidat DNS", "Direcciones candidatas de DNS", "Endereços candidatos do DNS",if(h.dns.candidateAddresses.isEmpty()) w.missing else w.redacted)
                    row("Special/Fake-IP observation","特殊 / Fake-IP 观察","Pengamatan alamat khusus/Fake-IP", "Observación de dirección especial/Fake-IP", "Observação de endereço especial/Fake-IP",w.yesNo(h.dns.fakeIpDetected))
                    row("TCP stage","TCP 阶段","Tahap TCP", "Etapa TCP", "Etapa TCP",w.code(h.tcp.status));row("TCP duration","TCP 耗时","Durasi TCP", "Duración TCP", "Duração do TCP",number(h.tcp.durationMs))
                    h.tcp.attempts.take(8).forEach {a->row("TCP attempt","TCP 尝试","Percobaan TCP", "Intento TCP", "Tentativa TCP",w.code(a.outcome)+"; "+(number(a.durationMs)?:w.missing))}
                    row("TLS stage","TLS 阶段","Tahap TLS", "Etapa TLS", "Etapa TLS",w.code(h.tls.status));row("TLS stage duration","TLS 阶段耗时","Durasi tahap TLS", "Duración de la etapa TLS", "Duração da etapa TLS",number(h.tls.durationMs))
                    tls(h.tls.result)
                    head("HTTP evidence","HTTP 证据","Bukti HTTP", "Datos HTTP", "Evidências de HTTP")
                    val http=h.http
                    row("HTTP response","HTTP 响应","Respons HTTP", "Respuesta HTTP", "Resposta HTTP",when {
                        http?.responded==true -> w.t("Response received","已收到响应","Respons diterima", "Respuesta recibida", "Resposta recebida")
                        h.httpFailure!=null || http?.failureReason!=null -> w.t("Failed","检测失败","Gagal", "Falló", "Falhou")
                        http==null -> w.unmeasured
                        else -> w.missing
                    })
                    row("HTTP actual transport","HTTP 实际路径","Jalur HTTP aktual", "Transporte HTTP utilizado", "Transporte HTTP utilizado",http?.transportPath?.let(w::code))
                    row("HTTP status","HTTP 状态码","Status HTTP", "Estado HTTP", "Estado HTTP",http?.statusCode?.takeIf {it in 100..599}?.toString())
                    row("HTTP protocol","HTTP 协议","Protokol HTTP", "Protocolo HTTP", "Protocolo HTTP",http?.protocol?.let(w::code))
                    row("HTTP duration","HTTP 耗时","Durasi HTTP", "Duración HTTP", "Duração do HTTP",number(http?.durationMs))
                    row("HTTP failure category","HTTP 失败类别","Kategori kegagalan HTTP", "Categoría de fallo HTTP", "Categoria da falha de HTTP",(h.httpFailure ?: http?.failureReason)?.let(w::code))
                    row("Redirect failure category","重定向失败类别","Kategori kegagalan pengalihan", "Categoría de fallo de redirección", "Categoria da falha de redirecionamento",h.redirectFailure?.let(w::code))
                    row("Location","Location","Location", "Location", "Location",http?.responseHeaders?.location?.let {safeUrl(it,w.redacted)})
                    row("Content-Type","Content-Type","Content-Type", "Content-Type", "Content-Type",safeToken(http?.responseHeaders?.contentType
                        ?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT),contentTypes,w.redacted))
                }
                if(s.hops.size>16) row("Further requests","其余请求","Permintaan selanjutnya", "Más solicitudes", "Outras solicitações",w.redacted)
                head("Recorded findings","已记录的诊断项","Temuan tercatat", "Observaciones registradas", "Constatações registradas")
                s.findings.take(64).forEach {lines+=WebExportLine(w.code(it.severity)+": "+w.code(it.code))}
                // Finding arguments may contain URL paths, server text or local identities: never dump them.
                row("Finding free text / headers / certificate identities","诊断自由文本 / 原始响应头 / 证书身份字段","Teks bebas temuan / header / identitas sertifikat", "Texto libre de observaciones / cabeceras / identidades de certificados", "Texto livre das constatações / cabeçalhos / identidades dos certificados",w.redacted)
                head("Recommendations","建议","Rekomendasi", "Recomendaciones", "Recomendações")
                s.recommendations.take(32).forEach {lines+=WebExportLine(w.code(it.code))}
                w.t("LinkBeacon Website Diagnostics report","LinkBeacon 网站诊断报告","Laporan Diagnostik Situs Web LinkBeacon", "Informe de diagnóstico de sitios web de LinkBeacon", "Relatório de diagnóstico de sites do LinkBeacon")
            }
        }
        head("Privacy","隐私","Privasi", "Privacidad", "Privacidade")
        lines+=WebExportLine(w.t("Local export with redaction. Public target names and observed results can still identify a service. Review before sharing.",
            "本地导出已脱敏。公开目标名称与检测结果仍可能标识某项服务，请检查后再分享。","Ekspor lokal telah disamarkan. Nama target publik dan hasil pengamatan masih dapat mengidentifikasi layanan. Periksa sebelum berbagi.", "Exportación local con datos ocultos. Los destinos públicos y los resultados observados aún pueden identificar un servicio. Revisa el informe antes de compartirlo.", "Exportação local com dados ocultados. Os destinos públicos e os resultados observados ainda podem identificar um serviço. Revise o relatório antes de compartilhar."))
        return WebExportDocument(title,lines.toList(),language)
    }
    private fun safeToken(v:String?,allowed:Set<String>,redacted:String)=v?.let {if(it in allowed) it else redacted}
    private val contentTypes=setOf("text/html","text/plain","text/css","text/xml","application/json",
        "application/xml","application/xhtml+xml","application/pdf","application/octet-stream",
        "image/png","image/jpeg","image/gif","image/webp","image/svg+xml")
    private val protocols=setOf("TLSv1.3","TLSv1.2","TLSv1.1","TLSv1","SSLv3")
    private val ciphers=setOf("TLS_AES_128_GCM_SHA256","TLS_AES_256_GCM_SHA384","TLS_CHACHA20_POLY1305_SHA256")+
        listOf("ECDHE_RSA","ECDHE_ECDSA","DHE_RSA","RSA").flatMap {k->
            listOf("AES_128_GCM_SHA256","AES_256_GCM_SHA384","AES_128_CBC_SHA","AES_256_CBC_SHA","CHACHA20_POLY1305_SHA256").map {"TLS_${k}_WITH_$it"}
        }
    /** All numeric connect/DNS addresses are omitted, including public ones, in policy v1. */
    internal fun publicHost(value:String?,redacted:String):String? {
        if(value==null) return null
        if(value.length>253 || value.any {it.isWhitespace() || it in "/:@%?#[]\\"}) return redacted
        val host=runCatching {IDN.toASCII(value.trimEnd('.'),IDN.USE_STD3_ASCII_RULES).lowercase(Locale.ROOT)}.getOrNull() ?: return redacted
        val labels=host.split('.')
        val local=setOf("local","localdomain","localhost","lan","internal","home","corp","test","example","invalid","arpa","onion")
        if(labels.size<2 || labels.last() in local || labels.last().all(Char::isDigit) ||
            labels.any {it.isEmpty() || it.length>63 || it.startsWith('-') || it.endsWith('-')} ||
            !labels.last().matches(Regex("[a-z]{2,63}|xn--[a-z0-9-]+"))) return redacted
        return host
    }
    internal fun safeUrl(value:String,redacted:String):String = runCatching {
        if(value.length>8192 || value.any {it.code<32 || it=='\\'}) return redacted
        val u=URI(value)
        if(u.scheme !in setOf("http","https") || u.isOpaque) return redacted
        val host=publicHost(u.host,redacted) ?: return redacted
        if(host==redacted || u.port !in -1..65535 || u.port==0) return redacted
        val authority=host+(if(u.port!=-1) ":${u.port}" else "")
        val extra=u.rawUserInfo!=null || !u.rawPath.isNullOrEmpty() && u.rawPath!="/" || u.rawQuery!=null || u.rawFragment!=null
        "${u.scheme}://$authority/"+(if(extra) " [$redacted]" else "")
    }.getOrDefault(redacted)
}

internal class Words(private val language: WebExportLanguage) {
    fun t(en: String, cn: String, id: String, es: String, pt: String) = when (language) {
        WebExportLanguage.ENGLISH -> en
        WebExportLanguage.CHINESE -> cn
        WebExportLanguage.INDONESIAN -> id
        WebExportLanguage.SPANISH -> es
        WebExportLanguage.BRAZILIAN_PORTUGUESE -> pt
    }
    val missing get()=t("Not recorded","字段缺失","Tidak tercatat", "Sin registrar", "Não registrado")
    val unmeasured get()=t("Not measured","未检测","Belum diukur", "Sin medir", "Não medido")
    val redacted get()=t("Redacted","已脱敏","Disamarkan", "Oculto", "Oculto")
    fun yesNo(v:Boolean)=if(v) t("Yes","是","Ya", "Sí", "Sim") else t("No","否","Tidak", "No", "Não")
    fun code(v:Enum<*>)=when(v.name) {
        "HTTP_1_0" -> "HTTP/1.0"
        "HTTP_1_1" -> "HTTP/1.1"
        "HTTP_2" -> "HTTP/2"
        else -> when (language) {
            WebExportLanguage.CHINESE -> chinese[v.name] ?: v.name.replace('_',' ')
            WebExportLanguage.ENGLISH -> v.name.lowercase(Locale.ROOT).replace('_',' ')
            WebExportLanguage.SPANISH -> spanish[v.name] ?: v.name
            WebExportLanguage.BRAZILIAN_PORTUGUESE -> brazilianPortuguese[v.name] ?: v.name
            WebExportLanguage.INDONESIAN -> indonesian[v.name] ?: v.name
        }
    }
    private companion object {
        val spanish = mapOf(
            "NETWORK_UNREACHABLE" to "Red inaccesible",
            "HEALTHY" to "Normal",
            "ATTENTION" to "Requiere atención",
            "FAILED" to "Falló",
            "FAIL" to "Fallo",
            "PASS" to "Correcto",
            "SUCCESS" to "Éxito",
            "UNKNOWN" to "Desconocido",
            "NOT_STARTED" to "Sin iniciar",
            "NOT_EVALUATED" to "Sin evaluar",
            "NOT_APPLICABLE" to "No aplicable",
            "SKIPPED" to "Omitido",
            "STOPPED" to "Detenido",
            "NETWORK_CHANGED" to "La red cambió",
            "SYSTEM_TRUSTED" to "De confianza para el sistema",
            "UNTRUSTED" to "No confiable",
            "MATCH" to "Coincide",
            "MISMATCH" to "No coincide",
            "VALID" to "Válido",
            "EXPIRED" to "Caducado",
            "NOT_YET_VALID" to "Aún no válido",
            "DIRECT" to "Directo",
            "HTTP_PROXY" to "Proxy HTTP",
            "PAC" to "Ruta PAC",
            "UNKNOWN_PROXY" to "Ruta de proxy desconocida",
            "CONNECTED" to "Conectado",
            "REFUSED" to "Rechazado",
            "TIMEOUT" to "Tiempo agotado",
            "UNREACHABLE" to "Inaccesible",
            "NO_ROUTE" to "Sin ruta",
            "CANCELLED" to "Cancelado",
            "TCP_CONNECTED" to "Conexión TCP establecida",
            "TCP_REFUSED" to "Conexión TCP rechazada",
            "TCP_TIMEOUT" to "Tiempo de TCP agotado",
            "TCP_UNREACHABLE" to "Destino TCP inaccesible",
            "TCP_NO_ROUTE" to "Sin ruta TCP",
            "TCP_ERROR" to "Error TCP",
            "TLS_CONNECTED" to "Conexión TLS establecida",
            "TLS_HANDSHAKE_SUCCEEDED" to "Negociación TLS correcta",
            "TLS_HANDSHAKE_FAILED" to "Falló la negociación TLS",
            "TLS_TIMEOUT" to "Tiempo de TLS agotado",
            "TLS_PROTOCOL_ERROR" to "Error de protocolo TLS",
            "TLS_FAILURE" to "Fallo TLS",
            "TRUST_FAILED" to "Falló la verificación de confianza",
            "TLS_TRUST_FAILED" to "Falló la verificación de confianza TLS",
            "HOSTNAME_MISMATCH" to "El nombre de host no coincide",
            "TLS_HOSTNAME_MISMATCH" to "El nombre de host TLS no coincide",
            "TRUSTED" to "De confianza",
            "HOSTNAME_MATCH" to "El nombre de host coincide",
            "SELF_SIGNED" to "Autofirmado",
            "EXPIRING_SOON" to "Próximo a caducar",
            "NO_CERTIFICATE" to "Sin certificado",
            "CERTIFICATE_EXPIRED" to "Certificado caducado",
            "CERTIFICATE_NOT_YET_VALID" to "Certificado aún no válido",
            "VPN_ACTIVE" to "VPN activa",
            "DNS_NXDOMAIN" to "Dominio inexistente",
            "NXDOMAIN" to "Dominio inexistente",
            "DNS_NO_RECORDS" to "Sin registros DNS",
            "NO_RECORDS" to "Sin registros",
            "DNS_TIMEOUT" to "Tiempo de DNS agotado",
            "DNS_FAILED" to "Falló DNS",
            "DNS_RESOLUTION_SUCCEEDED" to "Resolución DNS correcta",
            "FAKE_IP_DETECTED" to "Se detectó una dirección especial",
            "NETWORK_ERROR" to "Error de red",
            "INVALID_RESPONSE" to "Respuesta no válida",
            "UNEXPECTED_ERROR" to "Error inesperado",
            "NO_USABLE_ADDRESS" to "Sin dirección utilizable",
            "INVALID_QUERY" to "Consulta no válida",
            "INVALID_TARGET" to "Destino no válido",
            "INVALID_PORT" to "Puerto no válido",
            "INVALID_URL" to "URL no válida",
            "INVALID_HOST" to "Host no válido",
            "UNSUPPORTED_SCHEME" to "Esquema no compatible",
            "USER_INFO_NOT_SUPPORTED" to "No se admiten credenciales en la URL",
            "UNSUPPORTED_SCOPE" to "Ámbito de dirección no compatible",
            "UNSUPPORTED_IPV6_SCOPE" to "Ámbito IPv6 no compatible",
            "SESSION_TIMEOUT" to "Tiempo de sesión agotado",
            "CONNECT_TIMEOUT" to "Tiempo de conexión agotado",
            "HEADERS_TIMEOUT" to "Tiempo de espera de cabeceras agotado",
            "CONNECTION_FAILED" to "Falló la conexión",
            "PROXY_FAILURE" to "Fallo de proxy",
            "CLEARTEXT_NOT_PERMITTED" to "No se permite la conexión sin cifrar",
            "HTTP_RESPONDED" to "Respuesta HTTP recibida",
            "HTTP_AUTH_REQUIRED" to "HTTP requiere autenticación",
            "HTTP_PROXY_AUTH_REQUIRED" to "El proxy HTTP requiere autenticación",
            "HTTP_FORBIDDEN" to "Acceso HTTP prohibido",
            "HTTP_NOT_FOUND" to "Recurso HTTP no encontrado",
            "HTTP_RATE_LIMITED" to "Frecuencia de solicitudes HTTP limitada",
            "HTTP_SERVER_ERROR" to "Error de servidor HTTP",
            "HTTP_FAILED" to "Fallo HTTP",
            "REDIRECTED" to "Solicitud redirigida",
            "REDIRECT_LOOP" to "Bucle de redirección",
            "LOOP" to "Bucle de redirección",
            "TOO_MANY_REDIRECTS" to "Demasiadas redirecciones",
            "REDIRECT_INVALID" to "Redirección no válida",
            "LOCATION_MISSING" to "Falta la cabecera Location",
            "INVALID_LOCATION" to "Location no válido",
            "CLEARTEXT_USED" to "Se usó HTTP sin cifrar",
            "HTTPS_DOWNGRADE" to "Cambio de HTTPS a HTTP",
            "PROXY_PATH_USED" to "Se usó la ruta de proxy",
            "INFO" to "Información",
            "NOTICE" to "Aviso",
            "WARNING" to "Advertencia",
            "ERROR" to "Error",
            "CHECK_HOST_AND_PORT" to "Revisa el host y el puerto",
            "CHECK_DOMAIN_SPELLING" to "Revisa la escritura del dominio",
            "CHECK_DNS_CONFIGURATION" to "Revisa la configuración DNS",
            "CHECK_SERVICE_PORT" to "Revisa el puerto del servicio",
            "CHECK_FIREWALL_OR_PATH" to "Revisa el firewall y la ruta de red",
            "CHECK_PRIVATE_CA_OR_SELF_SIGNED" to "Revisa la CA privada o el certificado autofirmado",
            "CHECK_CERTIFICATE_SAN" to "Revisa el SAN del certificado",
            "RENEW_CERTIFICATE" to "Renueva el certificado",
            "CHECK_DEVICE_AND_SERVER_TIME" to "Revisa la hora del dispositivo y del servidor",
            "RETRY_ON_STABLE_NETWORK" to "Repite la prueba en una red estable",
            "CHECK_AUTHENTICATION" to "Revisa la autenticación",
            "CHECK_ACCESS_POLICY" to "Revisa la política de acceso",
            "CHECK_RESOURCE_PATH" to "Revisa la ruta del recurso",
            "RETRY_AFTER_RATE_LIMIT" to "Inténtalo de nuevo cuando se levante el límite",
            "CHECK_SERVER_OR_UPSTREAM" to "Revisa el servidor o el servicio ascendente",
            "CHECK_PROXY_CONFIGURATION" to "Revisa la configuración de proxy",
        )
        val brazilianPortuguese = mapOf(
            "NETWORK_UNREACHABLE" to "Rede inacessível",
            "HEALTHY" to "Normal",
            "ATTENTION" to "Requer atenção",
            "FAILED" to "Falhou",
            "FAIL" to "Falha",
            "PASS" to "Aprovado",
            "SUCCESS" to "Êxito",
            "UNKNOWN" to "Desconhecido",
            "NOT_STARTED" to "Não iniciado",
            "NOT_EVALUATED" to "Não avaliado",
            "NOT_APPLICABLE" to "Não se aplica",
            "SKIPPED" to "Ignorado",
            "STOPPED" to "Interrompido",
            "NETWORK_CHANGED" to "A rede mudou",
            "SYSTEM_TRUSTED" to "Confiável para o sistema",
            "UNTRUSTED" to "Não confiável",
            "MATCH" to "Corresponde",
            "MISMATCH" to "Não corresponde",
            "VALID" to "Válido",
            "EXPIRED" to "Expirado",
            "NOT_YET_VALID" to "Ainda não válido",
            "DIRECT" to "Direto",
            "HTTP_PROXY" to "Proxy HTTP",
            "PAC" to "Rota PAC",
            "UNKNOWN_PROXY" to "Rota de proxy desconhecida",
            "CONNECTED" to "Conectado",
            "REFUSED" to "Recusado",
            "TIMEOUT" to "Tempo esgotado",
            "UNREACHABLE" to "Inacessível",
            "NO_ROUTE" to "Sem rota",
            "CANCELLED" to "Cancelado",
            "TCP_CONNECTED" to "Conexão TCP estabelecida",
            "TCP_REFUSED" to "Conexão TCP recusada",
            "TCP_TIMEOUT" to "Tempo de TCP esgotado",
            "TCP_UNREACHABLE" to "Destino TCP inacessível",
            "TCP_NO_ROUTE" to "Sem rota TCP",
            "TCP_ERROR" to "Erro de TCP",
            "TLS_CONNECTED" to "Conexão TLS estabelecida",
            "TLS_HANDSHAKE_SUCCEEDED" to "Negociação TLS bem-sucedida",
            "TLS_HANDSHAKE_FAILED" to "Falha na negociação TLS",
            "TLS_TIMEOUT" to "Tempo de TLS esgotado",
            "TLS_PROTOCOL_ERROR" to "Erro de protocolo TLS",
            "TLS_FAILURE" to "Falha de TLS",
            "TRUST_FAILED" to "Falha na verificação de confiança",
            "TLS_TRUST_FAILED" to "Falha na verificação de confiança TLS",
            "HOSTNAME_MISMATCH" to "O nome do host não corresponde",
            "TLS_HOSTNAME_MISMATCH" to "O nome do host TLS não corresponde",
            "TRUSTED" to "Confiável",
            "HOSTNAME_MATCH" to "O nome do host corresponde",
            "SELF_SIGNED" to "Autoassinado",
            "EXPIRING_SOON" to "Expira em breve",
            "NO_CERTIFICATE" to "Sem certificado",
            "CERTIFICATE_EXPIRED" to "Certificado expirado",
            "CERTIFICATE_NOT_YET_VALID" to "Certificado ainda não válido",
            "VPN_ACTIVE" to "VPN ativa",
            "DNS_NXDOMAIN" to "Domínio inexistente",
            "NXDOMAIN" to "Domínio inexistente",
            "DNS_NO_RECORDS" to "Sem registros DNS",
            "NO_RECORDS" to "Sem registros",
            "DNS_TIMEOUT" to "Tempo de DNS esgotado",
            "DNS_FAILED" to "Falha de DNS",
            "DNS_RESOLUTION_SUCCEEDED" to "Resolução DNS bem-sucedida",
            "FAKE_IP_DETECTED" to "Endereço especial detectado",
            "NETWORK_ERROR" to "Erro de rede",
            "INVALID_RESPONSE" to "Resposta inválida",
            "UNEXPECTED_ERROR" to "Erro inesperado",
            "NO_USABLE_ADDRESS" to "Nenhum endereço utilizável",
            "INVALID_QUERY" to "Consulta inválida",
            "INVALID_TARGET" to "Destino inválido",
            "INVALID_PORT" to "Porta inválida",
            "INVALID_URL" to "URL inválida",
            "INVALID_HOST" to "Host inválido",
            "UNSUPPORTED_SCHEME" to "Esquema não compatível",
            "USER_INFO_NOT_SUPPORTED" to "Credenciais na URL não são aceitas",
            "UNSUPPORTED_SCOPE" to "Escopo de endereço não compatível",
            "UNSUPPORTED_IPV6_SCOPE" to "Escopo IPv6 não compatível",
            "SESSION_TIMEOUT" to "Tempo da sessão esgotado",
            "CONNECT_TIMEOUT" to "Tempo da conexão esgotado",
            "HEADERS_TIMEOUT" to "Tempo de espera dos cabeçalhos esgotado",
            "CONNECTION_FAILED" to "Falha na conexão",
            "PROXY_FAILURE" to "Falha no proxy",
            "CLEARTEXT_NOT_PERMITTED" to "Conexão sem criptografia não permitida",
            "HTTP_RESPONDED" to "Resposta HTTP recebida",
            "HTTP_AUTH_REQUIRED" to "HTTP exige autenticação",
            "HTTP_PROXY_AUTH_REQUIRED" to "O proxy HTTP exige autenticação",
            "HTTP_FORBIDDEN" to "Acesso HTTP proibido",
            "HTTP_NOT_FOUND" to "Recurso HTTP não encontrado",
            "HTTP_RATE_LIMITED" to "Frequência de solicitações HTTP limitada",
            "HTTP_SERVER_ERROR" to "Erro do servidor HTTP",
            "HTTP_FAILED" to "Falha de HTTP",
            "REDIRECTED" to "Solicitação redirecionada",
            "REDIRECT_LOOP" to "Ciclo de redirecionamento",
            "LOOP" to "Ciclo de redirecionamento",
            "TOO_MANY_REDIRECTS" to "Redirecionamentos em excesso",
            "REDIRECT_INVALID" to "Redirecionamento inválido",
            "LOCATION_MISSING" to "Cabeçalho Location ausente",
            "INVALID_LOCATION" to "Location inválido",
            "CLEARTEXT_USED" to "HTTP sem criptografia utilizado",
            "HTTPS_DOWNGRADE" to "Mudança de HTTPS para HTTP",
            "PROXY_PATH_USED" to "Rota de proxy utilizada",
            "INFO" to "Informação",
            "NOTICE" to "Aviso",
            "WARNING" to "Alerta",
            "ERROR" to "Erro",
            "CHECK_HOST_AND_PORT" to "Verifique o host e a porta",
            "CHECK_DOMAIN_SPELLING" to "Confira a grafia do domínio",
            "CHECK_DNS_CONFIGURATION" to "Verifique a configuração do DNS",
            "CHECK_SERVICE_PORT" to "Verifique a porta do serviço",
            "CHECK_FIREWALL_OR_PATH" to "Verifique o firewall e o caminho de rede",
            "CHECK_PRIVATE_CA_OR_SELF_SIGNED" to "Verifique a AC privada ou o certificado autoassinado",
            "CHECK_CERTIFICATE_SAN" to "Verifique o SAN do certificado",
            "RENEW_CERTIFICATE" to "Renove o certificado",
            "CHECK_DEVICE_AND_SERVER_TIME" to "Verifique o horário do dispositivo e do servidor",
            "RETRY_ON_STABLE_NETWORK" to "Repita o teste em uma rede estável",
            "CHECK_AUTHENTICATION" to "Verifique a autenticação",
            "CHECK_ACCESS_POLICY" to "Verifique a política de acesso",
            "CHECK_RESOURCE_PATH" to "Verifique o caminho do recurso",
            "RETRY_AFTER_RATE_LIMIT" to "Tente novamente após o fim da limitação",
            "CHECK_SERVER_OR_UPSTREAM" to "Verifique o servidor ou o serviço a montante",
            "CHECK_PROXY_CONFIGURATION" to "Verifique a configuração do proxy",
        )
        val indonesian = mapOf(
            "NETWORK_UNREACHABLE" to "Jaringan tidak terjangkau",
            "HEALTHY" to "Normal",
            "ATTENTION" to "Perlu perhatian",
            "FAILED" to "Gagal",
            "FAIL" to "Gagal",
            "PASS" to "Lulus",
            "SUCCESS" to "Berhasil",
            "UNKNOWN" to "Belum diketahui",
            "NOT_STARTED" to "Belum dimulai",
            "NOT_EVALUATED" to "Belum dievaluasi",
            "NOT_APPLICABLE" to "Tidak berlaku",
            "SKIPPED" to "Dilewati",
            "STOPPED" to "Dihentikan",
            "NETWORK_CHANGED" to "Jaringan berubah",
            "SYSTEM_TRUSTED" to "Dipercaya sistem",
            "UNTRUSTED" to "Tidak dipercaya",
            "MATCH" to "Cocok",
            "MISMATCH" to "Tidak cocok",
            "VALID" to "Valid",
            "EXPIRED" to "Kedaluwarsa",
            "NOT_YET_VALID" to "Belum berlaku",
            "DIRECT" to "Langsung",
            "HTTP_PROXY" to "Proksi HTTP",
            "PAC" to "Jalur PAC",
            "UNKNOWN_PROXY" to "Jalur proksi belum diketahui",
            "CONNECTED" to "Terhubung",
            "REFUSED" to "Ditolak",
            "TIMEOUT" to "Waktu habis",
            "UNREACHABLE" to "Tidak terjangkau",
            "NO_ROUTE" to "Tidak ada rute",
            "CANCELLED" to "Dibatalkan",
            "TCP_CONNECTED" to "TCP tersambung",
            "TCP_REFUSED" to "Koneksi TCP ditolak",
            "TCP_TIMEOUT" to "Waktu TCP habis",
            "TCP_UNREACHABLE" to "TCP tidak terjangkau",
            "TCP_NO_ROUTE" to "Tidak ada rute TCP",
            "TCP_ERROR" to "Kesalahan TCP",
            "TLS_CONNECTED" to "Handshake TLS berhasil",
            "TLS_HANDSHAKE_SUCCEEDED" to "Handshake TLS berhasil",
            "TLS_HANDSHAKE_FAILED" to "Handshake TLS gagal",
            "TLS_TIMEOUT" to "Waktu TLS habis",
            "TLS_PROTOCOL_ERROR" to "Kesalahan protokol TLS",
            "TLS_FAILURE" to "TLS gagal",
            "TRUST_FAILED" to "Verifikasi kepercayaan gagal",
            "TLS_TRUST_FAILED" to "Verifikasi kepercayaan TLS gagal",
            "HOSTNAME_MISMATCH" to "Nama host tidak cocok",
            "TLS_HOSTNAME_MISMATCH" to "Nama host TLS tidak cocok",
            "TRUSTED" to "Dipercaya",
            "HOSTNAME_MATCH" to "Nama host cocok",
            "SELF_SIGNED" to "Ditandatangani sendiri",
            "EXPIRING_SOON" to "Segera kedaluwarsa",
            "NO_CERTIFICATE" to "Sertifikat tidak tersedia",
            "CERTIFICATE_EXPIRED" to "Sertifikat kedaluwarsa",
            "CERTIFICATE_NOT_YET_VALID" to "Sertifikat belum berlaku",
            "VPN_ACTIVE" to "VPN aktif",
            "DNS_NXDOMAIN" to "Domain tidak ada",
            "NXDOMAIN" to "Domain tidak ada",
            "DNS_NO_RECORDS" to "DNS tanpa rekaman",
            "NO_RECORDS" to "Tidak ada rekaman",
            "DNS_TIMEOUT" to "Waktu DNS habis",
            "DNS_FAILED" to "DNS gagal",
            "DNS_RESOLUTION_SUCCEEDED" to "Resolusi DNS berhasil",
            "FAKE_IP_DETECTED" to "Alamat khusus terdeteksi",
            "NETWORK_ERROR" to "Kesalahan jaringan",
            "INVALID_RESPONSE" to "Respons tidak valid",
            "UNEXPECTED_ERROR" to "Kesalahan tak terduga",
            "NO_USABLE_ADDRESS" to "Tidak ada alamat yang dapat digunakan",
            "INVALID_QUERY" to "Kueri tidak valid",
            "INVALID_TARGET" to "Target tidak valid",
            "INVALID_PORT" to "Port tidak valid",
            "INVALID_URL" to "URL tidak valid",
            "INVALID_HOST" to "Host tidak valid",
            "UNSUPPORTED_SCHEME" to "Skema tidak didukung",
            "USER_INFO_NOT_SUPPORTED" to "Kredensial pengguna di URL tidak didukung",
            "UNSUPPORTED_SCOPE" to "Cakupan alamat tidak didukung",
            "UNSUPPORTED_IPV6_SCOPE" to "Cakupan IPv6 tidak didukung",
            "SESSION_TIMEOUT" to "Waktu sesi habis",
            "CONNECT_TIMEOUT" to "Waktu koneksi habis",
            "HEADERS_TIMEOUT" to "Waktu menunggu header habis",
            "CONNECTION_FAILED" to "Koneksi gagal",
            "PROXY_FAILURE" to "Proksi gagal",
            "CLEARTEXT_NOT_PERMITTED" to "Koneksi teks biasa tidak diizinkan",
            "HTTP_RESPONDED" to "Respons HTTP diterima",
            "HTTP_AUTH_REQUIRED" to "HTTP memerlukan autentikasi",
            "HTTP_PROXY_AUTH_REQUIRED" to "Proksi HTTP memerlukan autentikasi",
            "HTTP_FORBIDDEN" to "Akses HTTP dilarang",
            "HTTP_NOT_FOUND" to "Sumber daya HTTP tidak ditemukan",
            "HTTP_RATE_LIMITED" to "Laju permintaan HTTP dibatasi",
            "HTTP_SERVER_ERROR" to "Kesalahan server HTTP",
            "HTTP_FAILED" to "HTTP gagal",
            "REDIRECTED" to "Dialihkan",
            "REDIRECT_LOOP" to "Pengalihan berulang",
            "LOOP" to "Pengalihan berulang",
            "TOO_MANY_REDIRECTS" to "Terlalu banyak pengalihan",
            "REDIRECT_INVALID" to "Pengalihan tidak valid",
            "LOCATION_MISSING" to "Header Location tidak ada",
            "INVALID_LOCATION" to "Location tidak valid",
            "CLEARTEXT_USED" to "HTTP teks biasa digunakan",
            "HTTPS_DOWNGRADE" to "HTTPS diturunkan ke HTTP",
            "PROXY_PATH_USED" to "Jalur proksi digunakan",
            "INFO" to "Informasi",
            "NOTICE" to "Pemberitahuan",
            "WARNING" to "Peringatan",
            "ERROR" to "Kesalahan",
            "CHECK_HOST_AND_PORT" to "Periksa host dan port",
            "CHECK_DOMAIN_SPELLING" to "Periksa ejaan domain",
            "CHECK_DNS_CONFIGURATION" to "Periksa konfigurasi DNS",
            "CHECK_SERVICE_PORT" to "Periksa port layanan",
            "CHECK_FIREWALL_OR_PATH" to "Periksa firewall dan jalur jaringan",
            "CHECK_PRIVATE_CA_OR_SELF_SIGNED" to "Periksa CA privat atau sertifikat bertanda tangan sendiri",
            "CHECK_CERTIFICATE_SAN" to "Periksa SAN sertifikat",
            "RENEW_CERTIFICATE" to "Perbarui sertifikat",
            "CHECK_DEVICE_AND_SERVER_TIME" to "Periksa waktu perangkat dan server",
            "RETRY_ON_STABLE_NETWORK" to "Coba lagi di jaringan yang stabil",
            "CHECK_AUTHENTICATION" to "Periksa autentikasi",
            "CHECK_ACCESS_POLICY" to "Periksa kebijakan akses",
            "CHECK_RESOURCE_PATH" to "Periksa jalur sumber daya",
            "RETRY_AFTER_RATE_LIMIT" to "Coba kembali setelah pembatasan laju berakhir",
            "CHECK_SERVER_OR_UPSTREAM" to "Periksa server atau layanan hulu",
            "CHECK_PROXY_CONFIGURATION" to "Periksa konfigurasi proksi",
        )
        val chinese=mapOf(
            "HEALTHY" to "正常","ATTENTION" to "需注意","FAILED" to "失败","FAIL" to "失败","PASS" to "通过",
            "SUCCESS" to "成功","UNKNOWN" to "未确定","NOT_STARTED" to "未检测","NOT_EVALUATED" to "未评估",
            "NOT_APPLICABLE" to "不适用","SKIPPED" to "未执行","STOPPED" to "已停止","NETWORK_CHANGED" to "网络已变化",
            "SYSTEM_TRUSTED" to "系统信任","UNTRUSTED" to "不受信任","MATCH" to "匹配","MISMATCH" to "不匹配",
            "VALID" to "有效","EXPIRED" to "已过期","NOT_YET_VALID" to "尚未生效","DIRECT" to "直接连接",
            "HTTP_PROXY" to "HTTP 代理","PAC" to "PAC 路径","UNKNOWN_PROXY" to "未确定的代理路径",
            "CONNECTED" to "连接成功","REFUSED" to "连接被拒绝","TIMEOUT" to "超时","UNREACHABLE" to "不可达",
            "NO_ROUTE" to "无可用路由","CANCELLED" to "已取消","TCP_CONNECTED" to "TCP 连接成功",
            "TCP_REFUSED" to "TCP 连接被拒绝","TCP_TIMEOUT" to "TCP 超时","TCP_UNREACHABLE" to "TCP 不可达",
            "TCP_NO_ROUTE" to "TCP 无路由","TCP_ERROR" to "TCP 错误","TLS_CONNECTED" to "TLS 握手成功",
            "TLS_HANDSHAKE_SUCCEEDED" to "TLS 握手成功","TLS_HANDSHAKE_FAILED" to "TLS 握手失败",
            "TLS_TIMEOUT" to "TLS 超时","TLS_PROTOCOL_ERROR" to "TLS 协议错误","TLS_FAILURE" to "TLS 失败",
            "TRUST_FAILED" to "信任校验失败","TLS_TRUST_FAILED" to "TLS 信任校验失败","HOSTNAME_MISMATCH" to "域名不匹配",
            "TLS_HOSTNAME_MISMATCH" to "TLS 域名不匹配","TRUSTED" to "受信任","HOSTNAME_MATCH" to "域名匹配",
            "SELF_SIGNED" to "自签名","EXPIRING_SOON" to "即将过期","NO_CERTIFICATE" to "未取得证书",
            "CERTIFICATE_EXPIRED" to "证书已过期","CERTIFICATE_NOT_YET_VALID" to "证书尚未生效",
            "VPN_ACTIVE" to "检测到 VPN","DNS_NXDOMAIN" to "域名不存在","NXDOMAIN" to "域名不存在",
            "DNS_NO_RECORDS" to "DNS 无记录","NO_RECORDS" to "无记录","DNS_TIMEOUT" to "DNS 超时",
            "DNS_FAILED" to "DNS 失败","DNS_RESOLUTION_SUCCEEDED" to "DNS 解析成功","FAKE_IP_DETECTED" to "检测到特殊地址",
            "NETWORK_ERROR" to "网络错误","INVALID_RESPONSE" to "响应无效","UNEXPECTED_ERROR" to "未预期错误",
            "NO_USABLE_ADDRESS" to "没有可用地址","INVALID_QUERY" to "查询无效","INVALID_TARGET" to "目标无效",
            "INVALID_PORT" to "端口无效","INVALID_URL" to "URL 无效","INVALID_HOST" to "主机无效",
            "UNSUPPORTED_SCHEME" to "不支持的 URL 协议","USER_INFO_NOT_SUPPORTED" to "不支持 URL 用户凭据",
            "UNSUPPORTED_SCOPE" to "不支持的地址作用域","UNSUPPORTED_IPV6_SCOPE" to "不支持的 IPv6 作用域",
            "SESSION_TIMEOUT" to "会话超时","CONNECT_TIMEOUT" to "连接超时","HEADERS_TIMEOUT" to "响应头超时",
            "CONNECTION_FAILED" to "连接失败","PROXY_FAILURE" to "代理失败","CLEARTEXT_NOT_PERMITTED" to "不允许明文连接",
            "HTTP_RESPONDED" to "已收到 HTTP 响应","HTTP_AUTH_REQUIRED" to "HTTP 需要认证",
            "HTTP_PROXY_AUTH_REQUIRED" to "代理需要认证","HTTP_FORBIDDEN" to "HTTP 禁止访问","HTTP_NOT_FOUND" to "HTTP 资源不存在",
            "HTTP_RATE_LIMITED" to "HTTP 请求受限","HTTP_SERVER_ERROR" to "HTTP 服务器错误","HTTP_FAILED" to "HTTP 失败",
            "REDIRECTED" to "发生重定向","REDIRECT_LOOP" to "重定向循环","LOOP" to "重定向循环",
            "TOO_MANY_REDIRECTS" to "重定向过多","REDIRECT_INVALID" to "重定向无效","LOCATION_MISSING" to "缺少 Location",
            "INVALID_LOCATION" to "Location 无效","CLEARTEXT_USED" to "使用明文 HTTP","HTTPS_DOWNGRADE" to "HTTPS 降级",
            "PROXY_PATH_USED" to "使用代理路径","INFO" to "信息","NOTICE" to "提示","WARNING" to "警告","ERROR" to "错误",
            "CHECK_HOST_AND_PORT" to "检查主机和端口","CHECK_DOMAIN_SPELLING" to "检查域名拼写","CHECK_DNS_CONFIGURATION" to "检查 DNS 配置",
            "CHECK_SERVICE_PORT" to "检查服务端口","CHECK_FIREWALL_OR_PATH" to "检查防火墙和网络路径",
            "CHECK_PRIVATE_CA_OR_SELF_SIGNED" to "检查私有 CA 或自签名证书","CHECK_CERTIFICATE_SAN" to "检查证书域名",
            "RENEW_CERTIFICATE" to "更新证书","CHECK_DEVICE_AND_SERVER_TIME" to "检查设备和服务器时间",
            "RETRY_ON_STABLE_NETWORK" to "在稳定网络重试","CHECK_AUTHENTICATION" to "检查认证要求",
            "CHECK_ACCESS_POLICY" to "检查访问策略","CHECK_RESOURCE_PATH" to "检查资源路径","RETRY_AFTER_RATE_LIMIT" to "稍后重试",
            "CHECK_SERVER_OR_UPSTREAM" to "检查服务器或上游","CHECK_PROXY_CONFIGURATION" to "检查代理配置"
        )
    }
}
