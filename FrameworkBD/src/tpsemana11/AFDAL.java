/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package tpsemana11;

import java.sql.*;
import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
/**
/**
 *
 * @author asenj
 */
public class AFDAL {
private static Connection con;

    public static void conecta(String _bd)
    {
        Erro.setErro(false);
        try
        {
            Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
            con = DriverManager.getConnection("jdbc:ucanaccess://" + _bd);
        }
        catch (Exception e)
        {
            Erro.setErro(e.getMessage());
        }
    }
    public static void desconecta()
    {
        Erro.setErro(false);
        try 
        {
            con.close();
        }
        catch (Exception e)
        {
            Erro.setErro(e.getMessage());
        }
    }
    public static void executeSQL(String _sql)
    {
        Erro.setErro(false);
        try 
        {
            Statement st = con.createStatement();
            st.executeUpdate(_sql);
            st.close();
        }
        catch(Exception e)
        {
            Erro.setErro(e.getMessage());
        }
    }
    public static void executeSelect(String _sql, Object obj)
    {
        ResultSet rs;
        Erro.setErro(false);
        try
        {
            PreparedStatement st = con.prepareStatement(_sql);
            rs = st.executeQuery();
            if (rs.next())
            {
                Field[] f  = obj.getClass().getDeclaredFields();
                Method mtd;
                String aux;
                for(int i=0; i<f.length; ++i)
                {
                    aux="set"+f[i].getName().substring( 0, 1 ).toUpperCase() + f[i].getName().substring( 1 );
                    try 
                    {
                        mtd = obj.getClass().getMethod(aux, new Class[] {f[i].getType()});
                        mtd.invoke(obj, new Object[] {rs.getString(f[i].getName())});
                    }
                    catch(Exception e){}
                }
            }
            else
            {
                Erro.setErro(obj.getClass().getSimpleName() + " não localizado."); return; 
            }
            st.close();
        }
        catch (Exception e)
        {
            Erro.setErro(e.getMessage());
        }
    }
    
    public static void geraClasse(String _tabela, String _package)
    {
        File arquivo = new File(_tabela + ".java");
        ResultSet rs;
        ResultSetMetaData rsmd;
        
        conecta("Livros.mdb");
        Erro.setErro(false);
        try 
        {
            Statement st = con.createStatement();
            rs = st.executeQuery("Select * from " + ("Tab" + _tabela));
            rsmd = rs.getMetaData();
            String aux,aux2;
            
            FileWriter fw = new FileWriter(arquivo);
            fw.write("package " + _package + ";\n\n");
            fw.write("public class " + _tabela + " {\n\n");
            fw.write("public " + _tabela + "() {}\n\n");
            for (int i = 1; i <= rsmd.getColumnCount(); ++i)
            {
                aux = rsmd.getColumnName(i);
                fw.write("private String " + aux + ";\n");
            }
            fw.write("\n");
            for (int i = 1; i <= rsmd.getColumnCount(); ++i)
            {
                aux = rsmd.getColumnName(i);
                aux2 = aux.substring(0,1).toUpperCase() + aux.substring(1);
                fw.write("public void set" + aux2 + "(String _" + aux + ") {" + aux + "=_" + aux + ";}\n");
            }

            fw.write("}\n");
            fw.flush();
            fw.close();
            st.close();
        }
        catch(Exception e)
        {
            Erro.setErro(e.getMessage());
        }
        desconecta();
    }

    public static String serializaJSON(Object obj) 
    {
        Field[] f  = obj.getClass().getDeclaredFields();
        File arquivo = new File(obj.getClass().getSimpleName() + ".json");
        String sql = "{";
        Method mtd;

        for(int i=0; i<f.length; ++i)
        {
            sql += "\"" + f[i].getName() + "\":";
            try
            {
            String aux = "get" + f[i].getName().substring(0,1).toUpperCase() + f[i].getName().substring(1);
            mtd = obj.getClass().getMethod(aux);

            if (f[i].getType().getSimpleName().equals("String"))  
                sql += "\"" + mtd.invoke(obj) + "\"";
            else
                sql += mtd.invoke(obj);
            }
            catch(Exception e) {}
            if (i!=(f.length-1)) sql = sql + ", ";
        }
        sql += "}";
        try
        {
//            System.out.println(sql);
            FileWriter fw = new FileWriter(arquivo);
            fw.write(sql);
            fw.flush();
            fw.close();
            return sql;
        }
        catch (Exception e) { return "erro";}
    }
    
    public static String serializaXML(Object obj) 
    {
        Field[] f  = obj.getClass().getDeclaredFields();
        File arquivo = new File(obj.getClass().getSimpleName() + ".xml");
        String sql = "<" + obj.getClass().getSimpleName() + ">\n";
        Method mtd;

        for(int i=0; i<f.length; ++i)
        {
            sql += "<" + f[i].getName() + ">";
            try
            {
            String aux = "get" + f[i].getName().substring(0,1).toUpperCase() + f[i].getName().substring(1);
            mtd = obj.getClass().getMethod(aux);
            sql += mtd.invoke(obj);
            }
            catch(Exception e) {}
            sql += "</" + f[i].getName() + ">\n";
        }
        sql += "</" + obj.getClass().getSimpleName() + ">\n";
//        System.out.println(sql);
        try
        {
            FileWriter fw = new FileWriter(arquivo);
            fw.write(sql);
            fw.flush();
            fw.close();
            return sql;
        }
        catch (Exception e) {return "erro";}
    }
    
    public static void deserializaJSON(String _arquivo, Object obj){
            String json = _arquivo.substring(1).substring(0, _arquivo.length()-2);
            String[] chavesValores = json.split(", ");
            
            Method mtd;
            String aux;
            String [] metodos = new String[2];
            String [] valores = new String[2];
            String metodo;
            String valor;
            
            for(int i=0; i<chavesValores.length; ++i)
            {    
                metodo = chavesValores[i].split(":")[0];
                valor = chavesValores[i].split(":")[1];
                metodo = metodo.substring(1).substring(0,metodo.length()-2);
                valor = valor.substring(1).substring(0,valor.length()-2);
                aux = "set" + metodo.substring(0, 1).toUpperCase() + metodo.substring(1);
                try {
                    mtd = obj.getClass().getMethod(aux, new Class[]{metodo.getClass()});
                    mtd.invoke(obj, new Object[]{valor});
                }
                catch(Exception e){}
            }
    }
    public static void deserializaXML (String _arquivo, Object obj){
            Field[] f  = obj.getClass().getDeclaredFields();
            String abre, fecha;
            String valor;
            String aux;
            Method mtd;

            for(int i=0; i<f.length; ++i)
            {    
                abre = "<" + f[i].getName() + ">";
                fecha = "</" + f[i].getName() + ">";
                int inicio = _arquivo.indexOf(abre) + abre.length();
                int fim = _arquivo.indexOf(fecha);
                valor = _arquivo.substring(inicio, fim);
                aux = "set" + f[i].getName().substring(0,1).toUpperCase() + f[i].getName().substring(1);
                try {
                    mtd = obj.getClass().getMethod(aux, new Class[]{f[i].getType()});
                    mtd.invoke(obj, new Object[]{valor});
                }
                catch(Exception e){}
            }  
            
    }
    
}