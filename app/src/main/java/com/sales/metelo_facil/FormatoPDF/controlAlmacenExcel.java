package com.sales.metelo_facil.FormatoPDF;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Map;
import java.util.Set;

public class controlAlmacenExcel {
    private FileInputStream file;
    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private String xlFilePath;
    private Context context;
    private String numeroDoc;
    private File excelFile;

    public controlAlmacenExcel(Context context, String numeroDoc) {
        this.context = context;
        this.numeroDoc = numeroDoc;
    }

    public controlAlmacenExcel nuevoExcel(){
        try {

            String state = Environment.getExternalStorageState();
            if(Environment.MEDIA_MOUNTED.equals(state)) {
                File folder = new File(context.getExternalMediaDirs()[0], "PDFCSJ");

                if (!folder.exists()) {
                    folder.mkdirs();
                }

                excelFile = new File(folder, numeroDoc+".xlsx");
                this.xlFilePath = excelFile.getPath();
                workbook = new XSSFWorkbook();
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return this;
    }

    public void saveAndCloseTheFile(){
        try {
            FileOutputStream out = new FileOutputStream(xlFilePath);
            workbook.write(out);
            out.close();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void writeFullExcel(String sheetName, Map<String, Object[]> data){
        sheet = workbook.createSheet(sheetName);
        Set<String> keyset = data.keySet();
        int rowNumber = 0;
        for (String key : keyset){
            Row row = sheet.createRow(rowNumber++);
            Object[] objArr = data.get(key);
            int cellNumber = 0;
            for (Object obj : objArr){
                Cell cell = row.createCell(cellNumber++);
                if (obj instanceof String){
                    cell.setCellValue((String) obj);
                }
                else if (obj instanceof Integer){
                    cell.setCellValue((Integer) obj);
                }
            }
        }
    }

    public void appViewExcel() {
        if (excelFile.exists()) {
            try {
                Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", excelFile);

                /*Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri, "application/pdf");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                context.startActivity(intent);*/
                Intent share = new Intent();
                share.setAction(Intent.ACTION_SEND);
                share.setType("application/pdf");
                share.putExtra(Intent.EXTRA_STREAM, uri);
                share.setPackage("com.whatsapp");
                context.startActivity(share);

            } catch (ActivityNotFoundException e) {
                context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.adobe.reader")));
                Toast.makeText(context, "No cuentas con una aplicación para visualizar PDF.", Toast.LENGTH_SHORT).show();
            } catch (Exception exc) {
                Toast.makeText(context, "Error en appViewPDF: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, "No se encontro el archivo. " + xlFilePath, Toast.LENGTH_LONG).show();
        }
    }
}
