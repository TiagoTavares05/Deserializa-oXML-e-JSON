/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package tpsemana11;

/**
 *
 * @author MauricioAsenjo
 */
public class TPAula08 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        Livro umlivro = new Livro();
        
        //Teste para gerar classe a partir da tabela
        AFDAL.geraClasse("Livro", "qualquerum");

        umlivro.setTitulo("teste de titulo");
        umlivro.setAutor("teste de autor");
        umlivro.setEditora("teste de editora");
        umlivro.setAno("2026");
        umlivro.setLocalizacao("teste de local");
        AFDAL.serializaJSON(umlivro);
        AFDAL.serializaXML(umlivro);
        
        Livro outroLivro = new Livro();
//        AFDAL.deserializaJSON(AFDAL.serializaJSON(umlivro), outroLivro);
//        System.out.println(outroLivro.getTitulo());
//        System.out.println(outroLivro.getAutor());
//        System.out.println(outroLivro.getEditora());
//        System.out.println(outroLivro.getAno());
//        System.out.println(outroLivro.getLocalizacao());
        Livro outroLivro2 = new Livro();
        AFDAL.deserializaXML(AFDAL.serializaXML(umlivro), outroLivro2);
        System.out.println(outroLivro2.getTitulo());
        System.out.println(outroLivro2.getAutor());
        System.out.println(outroLivro2.getEditora());
        System.out.println(outroLivro2.getAno());
        System.out.println(outroLivro2.getLocalizacao());


    }
    
}
