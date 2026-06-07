package com.jenrise.serverless.ocr.service

import com.amazonaws.services.lambda.runtime.Context
import com.amazonaws.services.lambda.runtime.RequestStreamHandler
import com.amazonaws.services.lambda.runtime.events.S3Event
import com.amazonaws.services.s3.AmazonS3ClientBuilder
import com.amazonaws.services.s3.event.S3EventNotification.S3EventNotificationRecord
import com.amazonaws.services.s3.model.GetObjectRequest
import com.amazonaws.util.IOUtils
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import net.sourceforge.tess4j.Tesseract
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.select.Elements
import org.slf4j.LoggerFactory
import java.io.*
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream


class TextExtractHandler : RequestStreamHandler {
    val testDataLocationForTesseract ="/tmp/tessdata/"

    data class Normalize(val words:List<Word>){
        private val slf4jLogger = LoggerFactory.getLogger(this.javaClass)

        var gaps:List<Double> = (0..words.size-2).map{
            (Coords(words[it+1].coords).x0 - Coords(words[it].coords).x1).toDouble()
        }
        var distance = gaps
        //var deviation = Math.floor(stdDeviation(gaps))
        var columnCount = numberOfColumns(this.gaps)
        var average = average(gaps)
        var hasColumnData = columnCount > 1

        val result: List<List<Word>> get()  {
            slf4jLogger.info(this.words.map{it.text}.toString())
            return if (this.hasColumnData){
                val chunkingPos = (0..gaps.size-1).map{
                    if (gaps[it] > average) it else  -1
                }
                slf4jLogger.info("""${chunkingPos.joinToString(",")}""")
                (chunk(words,chunkingPos.filter{it != -1}))
            } else {
                listOf(words)
            }
        }

        private fun chunk(words:List<Word>,posArray:List<Int>):List<List<Word>>{
            if (posArray.size == 1 && posArray[0] == 0 && words.size == 1 ) {
                return listOf(words)
            } else {
                val result:MutableList<List<Word>> = mutableListOf()
                var begin = 0
                posArray.forEach {
                    result.add(words.slice(begin.rangeTo(it)))
                    begin = it+1
                }
                result.add(words.slice(begin.rangeTo(words.size-1)))
                return result
            }
        }

        private fun numberOfColumns(values:List<Double>):Int{
            val sorted = values.filter{ it > 0 }.sorted()
            slf4jLogger.info(sorted.joinToString (","));
            if (values.size  <= 1) return values.size
            if (stdDeviation(values) <= 10) return 1
            (1..4).forEach{
                val lastIndex = sorted.size-1 - it
                val slicedValues = sorted.slice(0..lastIndex)
                if (stdDeviation(slicedValues) <= 10) {
                    return it+1
                }
            }
            return -1
        }

        private fun stdDeviation(values:List<Double>):Double{
            return if (values.isEmpty()){
                0.0
            } else {
                val avg = average(values);
                val avgSquareDiff = average(values.map { (it - avg) * (it - avg) })
                Math.sqrt(avgSquareDiff)
            }
        }

        private fun average(values:List<Double>):Double = if (values.isEmpty()) 0.0 else values.reduce { sum, value -> sum + value } / values.size
    }
    data class NamedEntityRecognition(val text: String, val pos: String, val entityType: String)
    data class Line(val id: Int, val coords: String, val words: List<Word>, val line: Int, val col: Int)
    data class Word(val id: String, val coords: String, val text: String)
    data class Coords(val coordString: String) {
        val x0: Int = coordString.split(" ")[0].toInt()
        val y0: Int = coordString.split(" ")[1].toInt()
        val x1: Int = coordString.split(" ")[2].toInt()
        val y1: Int = coordString.split(" ")[3].toInt()
    }
    data class SmartText(val originalLines: List<Line>, val normalisedLines: List<Line>) {
        val originalText: String get() = originalLines.map { it.words.map { it.text }.joinToString(" ") }.joinToString(" ")
        val normalizedText: String get() = normalisedLines.map { it.words.map { it.text }.joinToString(" ") }.joinToString(" ")
        var names: List<NamedEntityRecognition>? = null;
        var nos: List<NamedEntityRecognition>? = null;
        val turnOffCategorization: Boolean = true;

    }

    data class TessData(val TMP_FOLDER:String = "/tmp" ){
        private val tessBucket:String = "attachment.billtrader.dev.au"
        private val tessKey:String = "tessdata.zip"
        private val zipFile:String = TMP_FOLDER+"/"+tessKey
        private val tmpPath = File(TMP_FOLDER)

        fun download():TessData{
            val s3Client = AmazonS3ClientBuilder.defaultClient()
            val s3Object = s3Client.getObject(
                    GetObjectRequest(tessBucket, tessKey)
            )
            val inputStream: InputStream = s3Object.objectContent
            java.nio.file.Files.copy(
                    inputStream, tmpPath.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
            IOUtils.closeQuietly(inputStream, null);
            return this;
        }

        fun extract(){
            val buffer = ByteArray(1024)
            val zis = ZipInputStream(FileInputStream(zipFile))
            var zipEntry = zis.nextEntry
            while (zipEntry != null) {
                val newFile = newFile(tmpPath, zipEntry)
                val fos = FileOutputStream(newFile)
                var len: Int
                while (zis.read(buffer).also { len = it } > 0) {
                    fos.write(buffer, 0, len)
                }
                fos.close()
                zipEntry = zis.nextEntry
            }
            zis.closeEntry()
            zis.close()
        }

        fun newFile(destinationDir:File, zipEntry:ZipEntry):File{
            val destFile:File =  File(destinationDir, zipEntry.getName());
            val destDirPath = destinationDir.getCanonicalPath();
            val destFilePath = destFile.getCanonicalPath();
            if (!destFilePath.startsWith(destDirPath + File.separator)) throw IOException("Entry is outside of the target dir:${zipEntry.name}")
            return destFile
        }

    }

    data class TargetFile(val TMP_FOLDER: String = "/tmp") {
        val uuid = UUID.randomUUID()
        val fileName = TMP_FOLDER + "/" + uuid.toString()
    }
    data class S3BucketUtil(val input: InputStream) {
        //1. Create S3Event from InputStream
        private val mapper = jacksonObjectMapper()
        private val s3Event = mapper.readValue<S3Event>(input)

        //2. Get Event notification record
        private val record: S3EventNotificationRecord = s3Event.records.first()

        //3. Get Bucket Name
        val name = record.s3.bucket.name

        //4. Get Key Name
        // Object key may have spaces or unicode non-ASCII characters.
        val key: String = record.s3.`object`.urlDecodedKey
    }
    data class S3File(val s3Bucket: S3BucketUtil) {
        val s3Client = AmazonS3ClientBuilder.defaultClient()
        val s3Object = s3Client.getObject(
                GetObjectRequest(s3Bucket.name, s3Bucket.key)
        )
        val inputStream: InputStream = s3Object.objectContent
    }

    fun initializeTessearact(input: InputStream){
        //Zip the file tessdata file - 32mb
        val path: Path = Paths.get(testDataLocationForTesseract)
        val isDir = Files.isDirectory(path)

        if (!isDir){
            TessData().download().extract()
        }
    }

    override fun handleRequest(input: InputStream, output: OutputStream, context: Context?) {
        val s3Bucket = S3BucketUtil(input);
        val inputStream = S3File(s3Bucket).inputStream
        val target = TargetFile()
        val targetFile = File(target.fileName)
        java.nio.file.Files.copy(
                inputStream,
                targetFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING);
        IOUtils.closeQuietly(inputStream, null);

        val pdfHocrText = pdf2Text(targetFile)
        val smartText: SmartText? = extract(pdfHocrText)
    }

    private fun pdf2Text(file: File): String {
        val tesseractDefaultLanguage = "eng"
        val instance = Tesseract()
        instance.setLanguage(tesseractDefaultLanguage);
        instance.setHocr(true);
        instance.setDatapath(testDataLocationForTesseract);
        return instance.doOCR(file)
    }
    private fun extract(pdfHocrText:String):SmartText?{
        val lines:Elements = Jsoup.parse(pdfHocrText).getElementsByClass("ocr_line");
        val originalLines:List<Line> = lines.mapIndexed { index,line ->
            Line(
                    id=lineId(line),
                    coords = coords(line.attr("title")),
                    words = words(line),
                    line = index,
                    col = 0
            )
        }
        val normalisedLines = lines.mapIndexed{index,line ->
            val lcoords = coords(line.attr("title"))
            val words = words(line)
            val id = lineId(line)
            var col=-1
            Normalize(words).result.filter{!it.isEmpty()}.map { words ->
                col++
                val newId = col*10000 + id
                val listOfWords = words
                Line(newId,lcoords,listOfWords,index,col)
            }
        }.flatMap{
            it
        }
        return SmartText(originalLines, normalisedLines.sortedBy { it.id})
    }
    private fun lineId(line: Element) = line.id().replace("line", "").replace("_", "").toInt()
    private fun coords(title:String) = title.replace("bbox","").split(";")[0].trim()
    private fun words(line:Element):List<Word> = line.getElementsByClass("ocrx_word").map {
        val id = it.id()
        val wcoords = coords(it.attr("title"))
        val text = it.text()
        Word(id, wcoords, text)
    }

}
//CREO





