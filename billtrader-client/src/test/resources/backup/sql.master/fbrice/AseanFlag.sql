USE [Inproma]
GO

/****** Object:  StoredProcedure [dbo].[FBR_sp_billtrader_aseanflag]    Script Date: 20200414 ******/
SET ANSI_NULLS ON
GO

SET QUOTED_IDENTIFIER ON
GO


/*
---------------------------------------------------------------------------------------------------
Name:         FBR_sp_billtrader_aseanflag
Description:  This procedure provides Asean flag data to a Billtrader process

Author:       JW
Date:         20200414
Primary User: Billtrader

History:
Date          Who           Description
---------------------------------------------------------------------------------------------------
20200414      JW           Initial version.
20220815      JW           Changed logic to incorporate easier ASEAN identification.
--------------------------------------------------------------------------------------------------------------------
*/

CREATE PROCEDURE [dbo].[FBR_sp_billtrader_aseanflag] --'527134ZA',null
    @IRN VARCHAR(30),
    @ASEANFlag VARCHAR(1) OUTPUT
as

select @ASEANFlag = case when c.subtype = 'AS' then 'Y' else 'N' end
       -- case when ta.GENERICKEY is null then 'N' else 'Y' end
       -- case when c.countrycode in ('SG','PH','MY','TH','VN','ID','KH','LA','LK') and isnull(ip.localclientflag,0) = 0 then 'Y' else 'N' end
from cases c
         inner join casename cn on cn.caseid = c.caseid
    and c.irn = @IRN and cn.nametype = 'I'
         left outer join ipname ip on ip.nameno = cn.nameno
         left outer join TABLEATTRIBUTES ta on ta.GENERICKEY = c.caseid
    and ta.tabletype = 5091
    and ta.tablecode = 104101
    and ta.PARENTTABLE = 'CASES'
    print @ASEANFlag


/*
exec FBR_sp_billtrader_aseanflag '123',@ASEANFlag OUTPUT
declare @sASEANFlag VARCHAR(1);
exec FBR_sp_billtrader_casedetail @IRN= '123',@ASEANFlag = @sASEANFlag OUTPUT
 */

GO


/*
 select @ASEANFlag = case when c.subtype = 'AS' then 'Y' else 'N' end
from cases c
where c.irn = @IRN
print @ASEANFlag
 */