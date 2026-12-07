public class Question {
    private final String question, optionA, optionB, optionC, optionD, correctAnswer;
    public Question(String question, String a, String b, String c, String d, String answer) {
        this.question=question; optionA=a; optionB=b; optionC=c; optionD=d;
        correctAnswer=answer.toUpperCase();
    }
    public String getQuestion(){return question;}
    public String getOptionA(){return optionA;}
    public String getOptionB(){return optionB;}
    public String getOptionC(){return optionC;}
    public String getOptionD(){return optionD;}
    public String getCorrectAnswer(){return correctAnswer;}
    private static String enc(String s){return java.util.Base64.getEncoder().encodeToString(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));}
    private static String dec(String s){return new String(java.util.Base64.getDecoder().decode(s),java.nio.charset.StandardCharsets.UTF_8);}
    public String toFileString(){return enc(question)+","+enc(optionA)+","+enc(optionB)+","+enc(optionC)+","+enc(optionD)+","+correctAnswer;}
    public static Question fromFileString(String line){
        String[] p=line.split(",",-1);
        if(p.length!=6) throw new IllegalArgumentException("Invalid question record");
        return new Question(dec(p[0]),dec(p[1]),dec(p[2]),dec(p[3]),dec(p[4]),p[5]);
    }
}
