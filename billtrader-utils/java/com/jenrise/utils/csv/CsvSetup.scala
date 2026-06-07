package com.jenrise.utils.csv

import java.text.SimpleDateFormat
import java.util
import java.util.Calendar

import scala.collection.JavaConversions._


class CsvSetup(val FIELD_SEPARATOR: String = ";", val TMP_PATH: String = "/tmp/", csvFiles: CsvFiles) {

  def fileName(context: String, dateFormat: DATEEXTENSION.Value): String = {
    val today = Calendar.getInstance.getTime
    val formatter = new SimpleDateFormat(dateFormat.toString)
    findCsvFileSetting(context).fileName.replace("<today_date>", formatter.format(today))
  }

  def findCsvFileSetting(context: String): CsvFile = {
    csvFiles.get().filter(csvFile => csvFile.context == context).headOption.getOrElse(CsvFile())
  }

  def getHeader(context: String): Array[String] = {
    val csvFieldDefns: util.List[CsvFieldDefn] = findCsvFileSetting(context).fieldDefns.get()
    if (!csvFieldDefns.isEmpty)
      csvFieldDefns.map(_.header).toArray
    else
      Array[String]()
  }

  def getFieldDefns(context: String): Array[CsvFieldDefn] = {
    scala.collection.JavaConverters.asScalaBuffer(findCsvFileSetting(context).fieldDefns.get()).toArray
  }

}

class CsvFieldDefn(var header: String, var methodName: String, var targetFormat: String)


class CsvFiles() {
  var files: util.Set[CsvFile] = new util.HashSet[CsvFile]()

  def add(file: CsvFile): CsvFiles = {
    files.add(file)
    this
  }

  def get(): util.Set[CsvFile] = files
}

object CsvFiles {
  def Create(): CsvFiles = {
    new CsvFiles()
  }
}

class CsvFieldDefns() {
  var fieldDefns: util.List[CsvFieldDefn] = new util.ArrayList[CsvFieldDefn]();

  def add(header: String, methodName: String, targetFormat: String): CsvFieldDefns = {
    fieldDefns.add(new CsvFieldDefn(header, methodName, targetFormat))
    this
  }

  def get(): util.List[CsvFieldDefn] = fieldDefns
}

object CsvFieldDefns {
  def Create(): CsvFieldDefns = {
    new CsvFieldDefns()
  }
}

case class CsvFile(val context: String = "unknown", val fileName: String = "unknown.csv", val fieldDefns: CsvFieldDefns = new CsvFieldDefns())


object DATEEXTENSION extends Enumeration {
  type DATAEXTENSION = Value
  val SIMPLE = Value("ddMMyy")
  val EXTENDED = Value("yyyyMMddHHmmss")
  val NONE = Value("");
}


