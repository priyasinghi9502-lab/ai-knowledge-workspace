package com.enterprise.ai.workspace.service;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import java.nio.charset.StandardCharsets;
import java.util.*;
@Service public class DocumentParser {
 public List<String> parse(MultipartFile f,String type) throws Exception {
 switch(type){case "PDF": try(var d=Loader.loadPDF(f.getBytes())){var out=new ArrayList<String>(); for(int i=1;i<=d.getNumberOfPages();i++){var s=new PDFTextStripper();s.setStartPage(i);s.setEndPage(i);out.add(s.getText(d));}return out;}
 case "DOCX": try(var d=new XWPFDocument(f.getInputStream());var x=new XWPFWordExtractor(d)){return List.of(x.getText());}
 case "PPTX": try(var d=new XMLSlideShow(f.getInputStream())){return d.getSlides().stream().map(s->s.getShapes().stream().filter(x->x instanceof XSLFTextShape).map(x->((XSLFTextShape)x).getText()).reduce("",(a,c)->a+"\n"+c)).toList();}
 default: if(!Set.of("TXT","MD","JAVA","TS","JS","PY","JSON","XML","YML","YAML","HTML","CSS","SQL","CSV","LOG","C","CPP","CS","GO","RS","SH").contains(type))throw new IllegalArgumentException("Unsupported file type: "+type);return List.of(new String(f.getBytes(),StandardCharsets.UTF_8)); }
 }
}