import java.util.*;
import java.io.*;

public class dataReader {
    File f;

    public dataReader(File f ){
        this.f = f;
    }
    public int splitCount() throws IOException{
        Scanner in = new Scanner(f);

        int count = 0;

        in.nextLine();
        in.nextLine();

        while(in.hasNext()){
            String[] s = in.nextLine().split(": ");
            if(s.length == 10){
                count++;
            }
        }
        in.close();
        return count;
    }



    public HashMap<String, Integer> dealerBust() throws IOException{
        Scanner in = new Scanner(f);
        
        HashMap<String, Integer> freq = new HashMap<>();
        
        in.nextLine();
        in.nextLine();

        while(in.hasNext()){
            String[] s = in.nextLine().split(": ");

            if(s.length == 10) {
                if (Integer.parseInt(s[3]) > 21) {
                    freq.put(s[s.length-2], freq.getOrDefault(s[s.length-2], 0) +1);

                }

                continue;
            }
            if (Integer.parseInt(s[2])> 21) {
                    freq.put(s[s.length-2], freq.getOrDefault(s[s.length-2], 0) +1);

            }
        }

        in.close();

        return freq;
    }


    public HashMap<String, Integer> countTC() throws IOException{
        Scanner in = new Scanner(f);
        
        HashMap<String, Integer> freq = new HashMap<>();
        
        in.nextLine();
        in.nextLine();


        while(in.hasNext()){
            String[] s = in.nextLine().split(": ");

            if(s.length == 10) {
                    freq.put(s[s.length-2], freq.getOrDefault(s[s.length-2], 0) +1);
                continue;
            }
            freq.put(s[s.length-2], freq.getOrDefault(s[s.length-2], 0) +1);

        }
        in.close();

        return freq;

    }

}