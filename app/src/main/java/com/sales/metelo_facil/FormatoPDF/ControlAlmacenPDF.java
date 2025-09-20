package com.sales.metelo_facil.FormatoPDF;

import static androidx.core.app.ActivityCompat.startActivityForResult;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.sales.metelo_facil.Modelos.DetalleOrdenCompra;
import com.sales.metelo_facil.Modelos.ordenCompraTerminado;
import com.sales.metelo_facil.R;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;

public class ControlAlmacenPDF {
    private Context context;
    private String numeroDoc;
    private File pdfFile;
    private Document document;
    private PdfWriter pdfWriter;
    private Paragraph paragraph;
    private Font fTitle = new Font(Font.FontFamily.HELVETICA, 15, Font.NORMAL);
    private Font fTitleNum= new Font(Font.FontFamily.HELVETICA, 15, Font.BOLD);
    private Font fSubTitle = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL);
    private Font fText = new Font(Font.FontFamily.HELVETICA, 7, Font.NORMAL);
    private Font fHeader = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL);

    public ControlAlmacenPDF(Context context, String numeroDoc) {
        this.context = context;
        this.numeroDoc = numeroDoc;
    }

    public void openDocument(){
        createFile();
        try {
            document = new Document(PageSize.A4, 30, 30, 10, 10);
            pdfWriter = PdfWriter.getInstance(document, new FileOutputStream(pdfFile));
            document.open();
        }
        catch (Exception exc){
            Toast.makeText(context, "Error en openDocument: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createFile(){
        try {
            String state = Environment.getExternalStorageState();
            if(Environment.MEDIA_MOUNTED.equals(state)){
                File folder = new File(context.getExternalMediaDirs()[0], "PDFCSJ");

                if (!folder.exists()){
                    folder.mkdirs();
                }
                pdfFile = new File(folder, numeroDoc+".pdf");

            }
        }catch (Exception exc){
            Toast.makeText(context, "Error en openDocument: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void closeDocument(){
        document.close();
    }

    public void addMetaData(String title, String subject, String author){
        document.addTitle(title);
        document.addSubject(subject);
        document.addAuthor(author);
    }

    public void addTitles(ordenCompraTerminado terminado){
        try{
            paragraph = new Paragraph();
            addChildP(new Paragraph("CONTROL DE RECEPCIÓN DE MERCADERIA", fTitle));
            addChildP(new Paragraph(numeroDoc, fTitleNum));
            paragraph.setAlignment(Element.ALIGN_CENTER);

            addChildP2(new Paragraph( "Fecha de recepcion: " + terminado.getFechaRecepcion(), fSubTitle));
            addChildP2(new Paragraph( "Fecha de ingreso: " + terminado.getFechaIngreso(), fSubTitle));
            addChildP2(new Paragraph( "Proveedor: " + terminado.getProveedor(), fSubTitle));
            addChildP2(new Paragraph( "Orden de compra: " + terminado.getNumeroOrdenCompra(), fSubTitle));
            addChildP2(new Paragraph( "Factura: " + terminado.getFacturaProveedor(), fSubTitle));
            addChildP2(new Paragraph( "Guía: " + terminado.getGuiaTransportista(), fSubTitle));
            addChildP2(new Paragraph( "Usuario: " + terminado.getUsuario(), fSubTitle));

            paragraph.setSpacingAfter(20);
            document.add(paragraph);
        }
        catch (Exception exc){
            Toast.makeText(context, "Error en addTitle: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void addChildP(Paragraph childParagraph){
        childParagraph.setAlignment(Element.ALIGN_CENTER);
        paragraph.add(childParagraph);
    }

    private void addChildP2(Paragraph childParagraph){
        childParagraph.setAlignment(Element.ALIGN_LEFT);
        paragraph.add(childParagraph);
    }

    private void addChildP3(Paragraph childParagraph){
        childParagraph.setAlignment(Element.ALIGN_RIGHT);
        paragraph.add(childParagraph);
    }

    public void createTable(String[] header, ArrayList<DetalleOrdenCompra> detalleOrdenCompras) {
        try {
            ArrayList<String[]> detalleOrdenComprasString = new ArrayList<String[]>();
            for (DetalleOrdenCompra tmp:detalleOrdenCompras) {
                Integer cantidadPqt = (int)tmp.getCantidadBase() / tmp.getFactor();
                Integer cantidadUnd = (int)tmp.getCantidadBase() % tmp.getFactor();
                detalleOrdenComprasString.add(new String[]{
                        tmp.getCodigo(),
                        tmp.getDescripcion(),
                        tmp.getUnidadRef() + "/" + tmp.getUnidad(),
                        cantidadPqt.toString(),
                        cantidadUnd.toString(),
                        tmp.getFechaVencimiento(),
                        tmp.getLote()
                });
            }

            paragraph = new Paragraph();
            PdfPTable pdfPTable = new PdfPTable(header.length);
            pdfPTable.setWidthPercentage(100);
            int[] medidaCelda = {7, 25, 10, 7, 7, 7, 8};
            pdfPTable.setWidths(medidaCelda);
            PdfPCell pdfPCell;
            for (int i = 0; i < header.length; i++) {
                pdfPCell = new PdfPCell(new Phrase(header[i], fHeader));
                pdfPCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                pdfPCell.setVerticalAlignment(Element.ALIGN_CENTER);
                pdfPCell.setFixedHeight(15);
                pdfPTable.addCell(pdfPCell);
            }
            for (int i = 0; i < detalleOrdenCompras.size(); i++) {
                String row[] = detalleOrdenComprasString.get(i);
                for (int j = 0; j < row.length; j++) {
                    if (j >= 3 && j <= 4){
                        pdfPCell = new PdfPCell(new Phrase(row[j], fText));
                        pdfPCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        pdfPCell.setVerticalAlignment(Element.ALIGN_CENTER);
                        pdfPCell.setFixedHeight(13);
                        pdfPCell.setBorder(Rectangle.BOX);
                        pdfPTable.addCell(pdfPCell);
                    }else {
                        pdfPCell = new PdfPCell(new Phrase(row[j], fText));
                        pdfPCell.setHorizontalAlignment(Element.ALIGN_LEFT);
                        pdfPCell.setVerticalAlignment(Element.ALIGN_CENTER);
                        pdfPCell.setFixedHeight(13);
                        pdfPCell.setBorder(Rectangle.BOX);
                        pdfPTable.addCell(pdfPCell);
                    }
                }
            }

            paragraph.add(pdfPTable);
            paragraph.setSpacingAfter(50);
            document.add(paragraph);
        }
        catch (Exception exc){
            Toast.makeText(context, "Error en createTable: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void addRechazados(String[] header, ArrayList<DetalleOrdenCompra> detalleOrdenComprasRechazo){
        try {

            paragraph = new Paragraph();
            addChildP(new Paragraph("RELACIÓN DE PRODUCTOS RECHAZADOS", fTitle));
            addChildP(new Paragraph(numeroDoc, fTitleNum));
            paragraph.setAlignment(Element.ALIGN_CENTER);
            paragraph.setSpacingAfter(20);
            document.add(paragraph);

            ArrayList<String[]> detalleOrdenComprasString = new ArrayList<String[]>();
            for (DetalleOrdenCompra tmp:detalleOrdenComprasRechazo) {
                Integer cantidadRechazada = tmp.getCantidadProveedor() - tmp.getCantidadBase();
                if (cantidadRechazada > 0){
                    Integer cantidadPqt = (int)cantidadRechazada / tmp.getFactor();
                    Integer cantidadUnd = (int)cantidadRechazada % tmp.getFactor();
                    detalleOrdenComprasString.add(new String[]{
                            tmp.getCodigo(),
                            tmp.getDescripcion(),
                            tmp.getUnidadRef() + "/" + tmp.getUnidad(),
                            cantidadPqt.toString(),
                            cantidadUnd.toString(),
                            ""
                    });
                }
            }

            if (detalleOrdenComprasString.size() > 0) {
                paragraph = new Paragraph();
                PdfPTable pdfPTable = new PdfPTable(header.length);
                pdfPTable.setWidthPercentage(100);
                int[] medidaCelda = {5, 20, 8, 5, 5, 27};
                pdfPTable.setWidths(medidaCelda);
                PdfPCell pdfPCell;
                for (int i = 0; i < header.length; i++) {
                    pdfPCell = new PdfPCell(new Phrase(header[i], fHeader));
                    pdfPCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    pdfPCell.setVerticalAlignment(Element.ALIGN_CENTER);
                    pdfPCell.setFixedHeight(15);
                    pdfPTable.addCell(pdfPCell);
                }
                for (int i = 0; i < detalleOrdenComprasString.size(); i++) {
                    String row[] = detalleOrdenComprasString.get(i);
                    for (int j = 0; j < row.length; j++) {
                        if (j >= 3 && j <= 4) {
                            pdfPCell = new PdfPCell(new Phrase(row[j], fText));
                            pdfPCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                            pdfPCell.setVerticalAlignment(Element.ALIGN_CENTER);
                            pdfPCell.setFixedHeight(13);
                            pdfPCell.setBorder(Rectangle.BOX);
                            pdfPTable.addCell(pdfPCell);
                        } else {
                            pdfPCell = new PdfPCell(new Phrase(row[j], fText));
                            pdfPCell.setHorizontalAlignment(Element.ALIGN_LEFT);
                            pdfPCell.setVerticalAlignment(Element.ALIGN_CENTER);
                            pdfPCell.setFixedHeight(13);
                            pdfPCell.setBorder(Rectangle.BOX);
                            pdfPTable.addCell(pdfPCell);
                        }
                    }
                }

                paragraph.add(pdfPTable);
                document.add(paragraph);
            }
        }
        catch (Exception exc){
            Toast.makeText(context, "Error en createTable: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void addFooter(){
        try {
            paragraph = new Paragraph();
            addChildP(new Paragraph("----------------------------------------------                                         ------------------------------------------------", fSubTitle));
            addChildP(new Paragraph("       Firma y Sello Receptor                                                      Firma y Sello Jefe de Almacén", fSubTitle));
            paragraph.setSpacingAfter(50);
            document.add(paragraph);

        } catch (Exception exc) {
            Toast.makeText(context, "Error en addFooter: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void addLogo(){
        try {
            Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.csj);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            Image imagen = Image.getInstance(stream.toByteArray());
            imagen.scaleToFit(60, 60);
            imagen.setAlignment(Element.ALIGN_LEFT);
            document.add(imagen);

        } catch (Exception exc){
            Toast.makeText(context, "Error en addLogo: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void appViewPDF(){
        if (pdfFile.exists()){
            try {
                Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", pdfFile);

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

            }catch (ActivityNotFoundException e){
                context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.adobe.reader")));
                Toast.makeText(context, "No cuentas con una aplicación para visualizar PDF.", Toast.LENGTH_SHORT).show();
            }
            catch (Exception exc){
                Toast.makeText(context, "Error en appViewPDF: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
        else {
            Toast.makeText(context, "No se encontro el archivo. "+ pdfFile.getPath(), Toast.LENGTH_LONG).show();
        }
    }
}
