package com.jenrise.utils.csv

import scala.beans.BeanProperty

class CsvPojo {
  @BeanProperty var field01: String = ""
  @BeanProperty var field02: String = ""
  @BeanProperty var field03: String = ""
  @BeanProperty var field04: String = ""
  @BeanProperty var field05: String = ""
  @BeanProperty var field06: String = ""
  @BeanProperty var field07: String = ""
  @BeanProperty var field08: String = ""
  @BeanProperty var field09: String = ""
  @BeanProperty var field10: String = ""
  @BeanProperty var field11: String = ""
  @BeanProperty var field12: String = ""
  @BeanProperty var field13: String = ""
  @BeanProperty var field14: String = ""
  @BeanProperty var field15: String = ""
  @BeanProperty var field16: String = ""
  @BeanProperty var field17: String = ""
  @BeanProperty var field18: String = ""
  @BeanProperty var field19: String = ""
  @BeanProperty var field20: String = ""
  @BeanProperty var field21: String = ""
  @BeanProperty var field22: String = ""
  @BeanProperty var field23: String = ""
  @BeanProperty var field24: String = ""
  @BeanProperty var field25: String = ""
  @BeanProperty var field26: String = ""
  @BeanProperty var field27: String = ""
  @BeanProperty var field28: String = ""
  @BeanProperty var field29: String = ""
  @BeanProperty var field30: String = ""
  @BeanProperty var field31: String = ""
  @BeanProperty var field32: String = ""
  @BeanProperty var field33: String = ""
  @BeanProperty var field34: String = ""
  @BeanProperty var field35: String = ""
  @BeanProperty var field36: String = ""
  @BeanProperty var field37: String = ""
  @BeanProperty var field38: String = ""
  @BeanProperty var field39: String = ""
  @BeanProperty var field40: String = ""
}

object CsvPojo {
  def getFieldNames: Array[String] =  {
    var runtimeMirror = scala.reflect.runtime.currentMirror
    runtimeMirror.classSymbol(this.getClass)
      .companion.asClass.toType.members
      .filter(!_.isMethod)
      .map(member => member.name.toString.trim)
      .toArray.sorted
  }

}