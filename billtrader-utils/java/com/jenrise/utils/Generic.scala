package com.jenrise.utils


import java.util.Date

import org.joda.time.DateTime
import org.springframework.util.JdkIdGenerator

import scala.collection.JavaConverters

class Generic()

case class OTP(val uuid: String, val expiryDate: Date)

object Generic {
  def OneTimePassword(offsetDays: Int): OTP = {
    var dateTime: DateTime = new DateTime();
    dateTime = dateTime.plusDays(offsetDays)
    val jdkIdGenerator: JdkIdGenerator = new JdkIdGenerator()
    OTP(jdkIdGenerator.generateId().toString(), dateTime.toDate)
  }

  def OneTimePassword(): OTP = {
    OneTimePassword(90)
  }

  def javaToSacala(javaList: java.util.List[Any]): List[Any] = {
    JavaConverters.asScalaBuffer(javaList).toList
  }


}

