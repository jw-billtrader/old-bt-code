SET QUOTED_IDENTIFIER OFF
GO
SET ANSI_NULLS ON
GO
-- ==================================================================
-- Author:		JW
-- Create date: 20171204
-- Description:	API to CHECK VENDOR NAME and RETURN VENDORCODE
-- Modifications:
-- Date			Who	Version	Description
-- ===========  ===	=======	===========
-- 20171204 JW  0.1     API CHK
-- 20200227 JW  0.2.    Changed from OR to AND
-- ==================================================================

CREATE PROCEDURE [dbo].[_rr_AP_VENDOR_CHK_API](@psName	NVARCHAR(1024), @sRESULTSTRING 	NVARCHAR(1024) out)
AS

SET NOCOUNT ON
SET CONCAT_NULL_YIELDS_NULL OFF

DECLARE @sSQLSTRING NVARCHAR (MAX)
DECLARE @sJSONRESULT NVARCHAR (MAX)
DECLARE @sMATCHESJSON NVARCHAR (MAX)
DECLARE @nVENDORNAMENO NVARCHAR (MAX)

SET @psName = replace(replace(replace(@psName,' ','<>'),'><',''),'<>',' ')

SET @sJSONRESULT = CONCAT('{"searchedFor" : "',@psName,'","matches" : [<matchesJson>]}')
SET @nVENDORNAMENO = (SELECT TOP 1 NAMENO FROM NAME WHERE NAME like '%' + @psName + '%' AND SUPPLIERFLAG = 1)
SET @sMATCHESJSON = '{"name":"shows name from Inprotech","code":"shows code from inprotech"}'

IF @nVENDORNAMENO IS NULL
BEGIN
    SET @sSQLSTRING = 'SELECT TOP 20 @sMATCHESJSON =  COALESCE(@sMATCHESJSON+'',''+CONCAT(''{"name":"'',name,''","code":"'',namecode,''"}''),''{"name":"shows name from Inprotech","code":"shows code from inprotech"}'') FROM NAME WHERE NAME LIKE ''' + replace(@psName, ' ','%'' AND NAME LIKE ''%') + '%'' AND SUPPLIERFLAG = 1 ORDER BY LEN(NAME) DESC'
END
ELSE
BEGIN
    SET @sSQLSTRING = 'SELECT TOP 20 @sMATCHESJSON =  COALESCE(@sMATCHESJSON+'',''+CONCAT(''{"name":"'',name,''","code":"'',namecode,''"}''),''{"name":"shows name from Inprotech","code":"shows code from inprotech"}'') FROM NAME WHERE NAME LIKE ''%' +  @psName + '%'' AND SUPPLIERFLAG = 1 ORDER BY LEN(NAME) DESC'
END

EXEC SP_EXECUTESQL @sSQLSTRING,
                     N'@sMATCHESJSON	VARCHAR(4000)	OUTPUT',
                     @sMATCHESJSON=@sMATCHESJSON	OUTPUT
SET @sRESULTSTRING  = (SELECT REPLACE(@sJSONRESULT,'<matchesJson>',@sMATCHESJSON))
GO