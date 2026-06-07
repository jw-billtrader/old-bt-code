import java.util.Date

import org.joda.time.DateTime
import org.springframework.util.JdkIdGenerator

class Generic()
case class OTP(val uuid:String, val expiryDate:Date)

object Generic {
  def OneTimePassword(offsetDays:Integer):OTP={
    var dateTime:DateTime = new DateTime();
    dateTime = dateTime.plusDays(offsetDays);
    val jdkIdGenerator:JdkIdGenerator = new JdkIdGenerator()
    OTP(jdkIdGenerator.generateId().toString(),dateTime.toDate)
  }

  def OneTimePassword():OTP={
    OneTimePassword(90)
  }
}

