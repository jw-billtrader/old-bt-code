package com.jenrise.billtrader.ocr.pdf2text

import com.jenrise.billtrader.ocr.Config
import net.sourceforge.tess4j.Tesseract
import org.apache.commons.codec.binary.Base64
import org.jsoup.Jsoup
import org.jsoup.select.Elements
import org.jsoup.nodes.Element
import org.slf4j.LoggerFactory
import java.io.File
import java.io.FileOutputStream

class Pdf2Text(val configName:String="ocr")  {

    private val slf4jLogger = LoggerFactory.getLogger(this.javaClass)
    val testDataLocationForTesseract = Config(configName).tessData
    val tesseractDefaultLanguage = "eng"
    val pdfPath = Config(configName).tessTmpPath

    private fun coords(title:String) = title.replace("bbox","").split(";")[0].trim()

    private fun words(line:Element):List<Word> = line.getElementsByClass("ocrx_word").map {
        val id = it.id()
        val wcoords = coords(it.attr("title"))
        val text = it.text()
        Word(id, wcoords, text)
    }

    private fun lineId(line:Element) = line.id().replace("line","").replace("_","").toInt()

    fun extract(pdfHocrText:String):SmartText?{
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
        val normalisedLines = lines.mapIndexed{index,line -> //.filter{it.id() == "line_1_2"}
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

    fun save(pdfString:String?=null,fileName:String?):File?{
        pdfString?.let {
            fileName?.let {
                savePdf(pdfString,fileName)?.let {
                    return it
                }
            }
        }
        fileName?.let {
            val file = File( "${pdfPath}/${fileName}")
            return file
        }
        return null
    }

    fun pdf2Text(file:File):String{
        val instance = Tesseract()
        instance.setLanguage(tesseractDefaultLanguage);
        instance.setHocr(true);
        instance.setDatapath(testDataLocationForTesseract);
        return instance.doOCR(file)
    }
    private fun savePdf(pdfString:String,fileName:String):File? {
        try {
            val file = File( "${pdfPath}/${fileName}.pdf")
            slf4jLogger.info("Begin: Saving Pdf")
            FileOutputStream(file).use { fos ->
                val decoder: ByteArray = Base64.decodeBase64(pdfString)
                fos.write(decoder)
                slf4jLogger.info("End: Saving Pdf")
                return file
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }
}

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
data class SmartText(val originalLines: List<Line>, val normalisedLines:List<Line>) {
    val originalText: String get() = originalLines.map { it.words.map { it.text }.joinToString(" ") }.joinToString(" ")
    val normalizedText: String get() = normalisedLines.map { it.words.map { it.text }.joinToString(" ") }.joinToString(" ")
    var names: List<NamedEntityRecognition>? = null;
    var nos: List<NamedEntityRecognition>? = null;
    val turnOffCategorization:Boolean = true;

    fun categorize() {
//        if (this.turnOffCategorization) return
//
//        val props = Properties()
//        props.setProperty("annotators", "tokenize,ssplit,pos,lemma,ner")
//        val pipeline = StanfordCoreNLP(props)
//
//        val docOriginal = CoreDocument(originalText)
//        pipeline.annotate(docOriginal);
//
//        val docNormalized = CoreDocument(normalizedText)
//        pipeline.annotate(docNormalized);
//
//        this.names = docNormalized.sentences().map {
//            NamedEntityRecognition(
//                    it.tokens().filter { it.tag().contains("NNP") }.map { it.originalText() }.filter { it.length > 0 }.joinToString(" "),
//                    "Names",
//                    "Names"
//            )
//        }.filter { it.text != "" }
//
//        this.nos = docNormalized.sentences().map {
//            NamedEntityRecognition(
//                    it.tokens().filter { it.tag().contains("CD") }.map { it.originalText() }.filter { it.length > 0 }.joinToString(" "),
//                    "Nos",
//                    "Nos"
//            )
//        }.filter { it.text != "" }
    }

}


data class NamedEntityRecognition(val text:String, val pos:String, val entityType:String)
data class Line(val id:Int, val coords:String,val words:List<Word>, val line:Int, val col:Int)
data class Word(val id:String, val coords:String, val text:String )
data class Coords(val coordString:String){
    val x0:Int = coordString.split(" ")[0].toInt()
    val y0:Int = coordString.split(" ")[1].toInt()
    val x1:Int = coordString.split(" ")[2].toInt()
    val y1:Int = coordString.split(" ")[3].toInt()
}

