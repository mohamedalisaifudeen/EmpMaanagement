package com.Assignment.Assignment.service;

import com.Assignment.Assignment.model.Employee;
import com.Assignment.Assignment.model.FlterData;
import com.Assignment.Assignment.repo.EmployeeRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import java.io.ByteArrayOutputStream;
import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.*;

@Service
public class EmployeeService {
    @Autowired
     EmployeeRepo employeeRepo;

    public List<Employee> findAllEmployee(){
        return employeeRepo.findAll();
    }

    public Employee findEmployeeById(int id){
        return employeeRepo.findById(id).get();
    }
    public byte[] generateEmployeeReport(Integer id) throws Exception{
        Employee emp=employeeRepo.findById(id).orElseThrow(
                ()->new RuntimeException("Employee not forund"));
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        Document document=new Document(PageSize.A4,34,34,34,34);
        PdfWriter.getInstance(document,out);

        document.open();

        Font title=FontFactory.getFont(FontFactory.HELVETICA_BOLD,18);
        Paragraph titleTxt=new Paragraph("Employee Details Report",title);
        titleTxt.setAlignment(Element.ALIGN_CENTER);
        titleTxt.setSpacingAfter(20);
        document.add(titleTxt);

        PdfPTable table=new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3,5});
        table.setSpacingBefore(10);

        Font headerFont=FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        Font valueFont=FontFactory.getFont(FontFactory.HELVETICA);

        addRow(table,"Employee Code",emp.getEmpCode(),headerFont,valueFont);
        addRow(table,"First Name",emp.getEmpFirstName(),headerFont,valueFont);
        addRow(table,"Last Name",emp.getLastName(),headerFont,valueFont);
        addRow(table,"Nic",emp.getNic(),headerFont,valueFont);
        addRow(table,"Mobile",emp.getMobileNumber(),headerFont,valueFont);
        addRow(table,"Email",emp.geteMail(),headerFont,valueFont);
        addRow(table,"Designation",emp.getDesignation(),headerFont,valueFont);
        addRow(table,"Status",emp.getStatus(),headerFont,valueFont);
        addRow(table,"Gender",emp.getGender(),headerFont,valueFont);
        addRow(table,"Dob",String.valueOf(emp.getDob()),headerFont,valueFont);
        addRow(table,"Address",emp.getAddress(),headerFont,valueFont);

        document.add(table);
        document.close();
        return out.toByteArray();

    }
    private void addRow(PdfPTable table,String label,String value,Font labelFont,Font valueFont){
        PdfPCell cell1=new PdfPCell(new Phrase(label,labelFont));
        cell1.setBackgroundColor(new Color(230,230,250));
        cell1.setPadding(8);

        PdfPCell cell2=new PdfPCell(new Phrase(value != null?value:"",valueFont));
        cell2.setPadding(8);

        table.addCell(cell1);
        table.addCell(cell2);
    }
    public Map<String,Long> getEmployeeCount(){
        Object[] data=employeeRepo.getEmployeesCount().get(0);

        Map<String,Long> counts=new HashMap<>();

        counts.put("total",((Number) data[0]).longValue());
        counts.put("active",((Number) data[1]).longValue());
        counts.put("inactive",((Number) data[2]).longValue());
        return counts;
    }



    public List<Employee> getFltEmployee(FlterData data){
        return employeeRepo.flterEmp(data.getCode(), data.getNic(), data.getName(), data.getStatus());
    }

    public String deleteEmp(Integer id){
        try{
            employeeRepo.deleteById(id);
            return "Success";
        }catch(Exception err){
            return "Error deleting the user";
        }


    }

    public Employee addEmployee(Employee emp){
        try{
            Employee employee=findEmployeeById(emp.getId());
            employee.setStatus(emp.getStatus());
            employee.setNic(emp.getNic());
            employee.setDesignation(emp.getDesignation());
            employee.setAddress(emp.getAddress());
            employee.setDob(emp.getDob());
            employee.seteMail(emp.geteMail());
            employee.setEmpFirstName(emp.getEmpFirstName());
            employee.setLastName(emp.getLastName());
            employeeRepo.save(employee);
        }catch (NullPointerException err){
            return employeeRepo.save(emp);
        }
        return emp;

    }

}
