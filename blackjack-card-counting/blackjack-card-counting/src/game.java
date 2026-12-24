import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;


public class game {
    ArrayList<Integer> deck = new ArrayList<>(Arrays.asList(2,2,2,2,3,3,3,3,4,4,4,4,5,5,5,5,6,6,6,6,7,7,7,7,8,8,8,8,9,9,9,9,10,10,10,10,10,10,10,10,10,10,10,10,10,10,10,10,11,11,11,11,
                                                            2,2,2,2,3,3,3,3,4,4,4,4,5,5,5,5,6,6,6,6,7,7,7,7,8,8,8,8,9,9,9,9,10,10,10,10,10,10,10,10,10,10,10,10,10,10,10,10,11,11,11,11,
                                                            2,2,2,2,3,3,3,3,4,4,4,4,5,5,5,5,6,6,6,6,7,7,7,7,8,8,8,8,9,9,9,9,10,10,10,10,10,10,10,10,10,10,10,10,10,10,10,10,11,11,11,11,
                                                            2,2,2,2,3,3,3,3,4,4,4,4,5,5,5,5,6,6,6,6,7,7,7,7,8,8,8,8,9,9,9,9,10,10,10,10,10,10,10,10,10,10,10,10,10,10,10,10,11,11,11,11,
                                                            2,2,2,2,3,3,3,3,4,4,4,4,5,5,5,5,6,6,6,6,7,7,7,7,8,8,8,8,9,9,9,9,10,10,10,10,10,10,10,10,10,10,10,10,10,10,10,10,11,11,11,11,
                                                            2,2,2,2,3,3,3,3,4,4,4,4,5,5,5,5,6,6,6,6,7,7,7,7,8,8,8,8,9,9,9,9,10,10,10,10,10,10,10,10,10,10,10,10,10,10,10,10,11,11,11,11));    
    float t = 0;
    float rc = 0;
    int dealer = 0;
    int player = 0;
    ArrayList<Integer> handP = new ArrayList<>();
    ArrayList<Integer> handD = new ArrayList<>();        
    int AceP = 0;
    int AceD = 0;
    boolean deviation = false;
    int addDouble = 1;
    boolean splitGame = false;
    ArrayList<Integer> hand2 = new ArrayList<>();
    int player2 = 0;

    static int winCount = 0;
    static int lossCount = 0;
    static int bjCount = 0;
    static int pushCount = 0;
    static int dbCount = 0;
    static int dbLossCount = 0;
    static int sCount = 0;
    static float sumResult = 0;
    static int splitCount = 0;

    int shuffleNum;
    static int gameNum = 0;
    public game(int s){
        shuffleNum = s;
    }

    public void shuffle(){
        Collections.shuffle(deck);
    }
    public String play(PrintWriter out){
        String s = start();
        gameNum++;
        out.println(toString() + s);
        //System.out.println(toString() + s);
        reset();
        
        //System.out.println("new hand");
        if(deck.size() < 62){
            //System.out.println("shuffles");
            return "Time to shuffle";
        }
        return play(out);
        //return "Time to shuffle";
    }

    public String start(){
        
        int card = deck.remove(0);
        player += card;
        rc += hiLoVal(card);
        handP.add(card);
        if(card == 11) {
            AceP++;
        }

        card = deck.remove(0);
        dealer += card;
        rc += hiLoVal(card);
        handD.add(card);
        if(card == 11) {
            AceD++;
        }

        card = deck.remove(0);
        player += card;
        rc += hiLoVal(card);
        handP.add(card);
        if(card == 11) {
            AceP++;
        }

        card = deck.remove(0);
        int holeCard = card;
        handD.add(card);
        if(card == 11) {
            AceD++;
        }
        t = rc/6;

        if(player == 21 || dealer + holeCard == 21) return resultBJ(holeCard);

        if(player > 21 && AceP > 0){
                player -= 10;
                AceP--;
        }

        String m = moves();
        if(m.equals("DOUBLE")){
            card = deck.remove(0);
            player += card;
            rc += hiLoVal(card);
            t = rc/6;
            handP.add(card);

            if(card == 11){
                AceP++;
            }

            if(player > 21 && AceP > 0){
                player -= 10;
                AceP--;
            }

            m ="STAND";
            addDouble = 2;
        }

        if(m.equals("SURRENDER")){
            dealer += holeCard;
                rc += hiLoVal(holeCard);
                t = rc/6;
                return resultS();
        }
        if(m.equals("SPLIT")){
            splitGame = true;
            splitCount++;

            if(handP.get(0) == 11){ //no resplit or hit no aces
                hand2.add(handP.remove(1));
                player -= hand2.get(0);
                player2 = hand2.get(0);
                
                card = deck.remove(0);
                player2 += card;
                rc += hiLoVal(card);
                t = rc/6;
                hand2.add(card);
            
                card = deck.remove(0);
                player += card;
                rc += hiLoVal(card);
                t = rc/6;
                handP.add(card);
                
                m = "STAND";

                dealer += holeCard;
                rc += hiLoVal(holeCard);
                t = rc/6;

                if(dealer > 21 && AceD > 0){
                        dealer -= 10;
                        AceD--;
                    }

                m = dealerMoves();
                while(!m.equals("STAND")){
                    card = deck.remove(0);
                    dealer += card;
                    rc += hiLoVal(card);
                    t = rc/6;
                    handD.add(card);

                    if(card == 11){
                        AceD++;
                    }
                    
                    if(dealer > 21 && AceD > 0){
                        dealer -= 10;
                        AceD--;
                    }

                    m = dealerMoves();
                }
                

                return resultSPLIT(hand2, player2, false);
            } //end of split aces
            
            int splitCard = player/2;
            boolean splitDOUBLE = false;
            handP.remove(0);
            player -= splitCard;

            card = deck.remove(0);
            player += card;
            rc += hiLoVal(card);
            t = rc/6;
            handP.add(card);
                
            m = moves();

            if(m.equals("DOUBLE")){
            card = deck.remove(0);
            player += card;
            rc += hiLoVal(card);
            t = rc/6;
            handP.add(card);

            if(card == 11){
                AceP++;
            }

            if(player > 21 && AceP > 0){
                player -= 10;
                AceP--;
            }

            m ="STAND";
            splitDOUBLE = true;
            }

            while(!m.equals("STAND")){
            card = deck.remove(0);
            player += card;
            rc += hiLoVal(card);
            t = rc/6;
            handP.add(card);

            if(card == 11){
                AceP++;
            }

            if(player > 21 && AceP > 0){
                player -= 10;
                AceP--;
            }
            if(player > 21 && AceP == 0){
                break;
            }

            m = moves();
            }

            hand2 = new ArrayList<>(handP);
            player2 = player;

            handP.clear();
            handP.add(splitCard);
            player = splitCard;

            card = deck.remove(0);
            player += card;
            rc += hiLoVal(card);
            t = rc/6;
            handP.add(card);
                
            m = moves();
        
            if(m.equals("DOUBLE")){
                card = deck.remove(0);
                player += card;
                rc += hiLoVal(card);
                t = rc/6;
                handP.add(card);

                if(card == 11){
                    AceP++;
                }

                if(player > 21 && AceP > 0){
                    player -= 10;
                    AceP--;
                }

                m ="STAND";
                addDouble = 2;
            }

            while(!m.equals("STAND")){
                card = deck.remove(0);
                player += card;
                rc += hiLoVal(card);
                t = rc/6;
                handP.add(card);

                if(card == 11){
                    AceP++;
                }

                if(player > 21 && AceP > 0){
                    player -= 10;
                    AceP--;
                }
                if(player > 21 && AceP == 0){
                    dealer += holeCard;
                    rc += hiLoVal(holeCard);
                    t = rc/6;
                    return resultSPLIT(hand2, player2, splitDOUBLE);
                }

                m = moves();
            }

            dealer += holeCard;
            rc += hiLoVal(holeCard);
            t = rc/6;

            if(dealer > 21 && AceD > 0){
                    dealer -= 10;
                    AceD--;
                }

            m = dealerMoves();
            while(!m.equals("STAND")){
                card = deck.remove(0);
                dealer += card;
                rc += hiLoVal(card);
                t = rc/6;
                handD.add(card);

                if(card == 11){
                    AceD++;
                }
                
                if(dealer > 21 && AceD > 0){
                    dealer -= 10;
                    AceD--;
                }

                m = dealerMoves();
            }

            return resultSPLIT(hand2, player2, splitDOUBLE);

        }//end of splitgame ahh code


        while(!m.equals("STAND")){
            card = deck.remove(0);
            player += card;
            rc += hiLoVal(card);
            t = rc/6;
            handP.add(card);

            if(card == 11){
                AceP++;
            }

            if(player > 21 && AceP > 0){
                player -= 10;
                AceP--;
            }
            if(player > 21 && AceP == 0){
                dealer += holeCard;
                rc += hiLoVal(holeCard);
                t = rc/6;
                return result();
            }

            m = moves();
        }

        dealer += holeCard;
        rc += hiLoVal(holeCard);
        t = rc/6;

        if(dealer > 21 && AceD > 0){
                dealer -= 10;
                AceD--;
            }

        m = dealerMoves();
        while(!m.equals("STAND")){
            card = deck.remove(0);
            dealer += card;
            rc += hiLoVal(card);
            t = rc/6;
            handD.add(card);

            if(card == 11){
                AceD++;
            }
            
            if(dealer > 21 && AceD > 0){
                dealer -= 10;
                AceD--;
            }

            m = dealerMoves();
        }

        return result();
    }

    public int hiLoVal(int c){
        if(c>=10) return -1;
        if(c<=6) return 1;
        return 0;
    }

    public String moves(){
        if(!splitGame){
            int card1 = handP.get(0);
            int card2 = handP.get(1);

            if(card1 == card2){
                switch (card1) {
                    case 11:
                        return "SPLIT";
                    case 10:
                        if(dealer == 4 && t >= 5.5) {deviation = true; return "SPLIT";}
                        if(dealer == 5 && t >= 4.5) {deviation = true; return "SPLIT";}
                        if(dealer == 6 && t >= 3.5) {deviation = true; return "SPLIT";}
                        break;
                    case 9:
                        if(dealer == 7) break;
                        if(dealer == 10) break;
                        if(dealer == 11) break;
                        return "SPLIT";
                    case 8: 
                        return "SPLIT";
                    case 7:
                        if(dealer > 7) break;
                        return "SPLIT";
                    case 6: 
                        if(dealer > 6) break;
                        return "SPLIT";
                    case 5:
                        break;
                    case 4:
                        if(dealer == 5) return "SPLIT";
                        if(dealer == 6) return "SPlIT";
                        break;
                    case 3:
                        if(dealer > 7) break;
                        return "SPLIT";
                    case 2:
                        if(dealer > 7) break;
                        return "SPLIT";
                    default:
                        return "SPLIT ERROR";
                }
            }
        }


        if(AceP > 0){
            switch (player) {
                case 19:
                   if(dealer == 4 && t >= 2.5) {deviation = true; return "HIT";}
                   if(dealer == 5 && t >= .5) {deviation = true; return "HIT";}
                   if(dealer == 6 && t <= 0) {deviation = true; return "HIT";}
                    return "STAND";
                case 18:
                    if(handP.size() == 2 && dealer < 7) return "DOUBLE";
                    if(dealer > 8) return "HIT";
                    return "STAND";
                case 17:
                    if(handP.size() == 2 && dealer > 2 && dealer < 7) return "DOUBLE";
                    if(handP.size() == 2 && dealer == 2 && t >= 0.5) {deviation = true; return "DOUBLE";}
                    return "HIT";
                case 16:
                    if(handP.size() == 2 && dealer > 3 && dealer < 7) return "DOUBLE";
                    return "HIT";
                case 15:
                    if(handP.size() == 2 && dealer > 3 && dealer < 7) return "DOUBLE";
                    return "HIT";
                case 14:
                    if(handP.size() == 2 && dealer > 4 && dealer < 7) return "DOUBLE";
                    return "HIT";
                case 13:
                    if(handP.size() == 2 && dealer > 4 && dealer < 7) return "DOUBLE";
                    return "HIT";
                default:
                    if(player > 19) return "STAND";
                    return "HIT";
            }
        }else{
            switch (player) {
                case 17:
                    if(handP.size() == 2 && dealer == 11 && !splitGame) return "SURRENDER";
                    return "STAND";
                case 16:
                    if(handP.size() == 2 && dealer == 11 && !splitGame) return "SURRENDER";
                    if(handP.size() == 2 && dealer == 10 && !splitGame) return "SURRENDER";
                    if(handP.size() == 2 && dealer == 9 && t >= -0.5 && !splitGame) {deviation = true; return "SURRENDER";}
                    if(handP.size() == 2 && dealer == 8 && t >= 3.5 && !splitGame) {deviation = true; return "SURRENDER";}
                    if(dealer == 11 && t >= 2.5) {deviation = true; return "STAND";}
                    if(dealer == 10 && t >= 0) {deviation = true; return "STAND";}
                    if(dealer == 9 && t >= 3.5) {deviation = true; return "STAND";}
                    if(dealer > 6) return "HIT";
                    return "STAND";
                case 15:
                    if(handP.size() == 2 && dealer == 11 && t >= 0.5 && !splitGame) {deviation = true; return "SURRENDER";}
                    if(handP.size() == 2 && dealer == 10 && t >= 0 && !splitGame) {deviation = true; return "SURRENDER";}
                    if(handP.size() == 2 && dealer == 9 && t >= 1.5 && !splitGame) {deviation = true; return "SURRENDER";}
                    if(dealer == 11 && t >= 4.5) {deviation = true; return "STAND";}
                    if(dealer == 10 && t >= 3.5) {deviation = true; return "STAND";}
                    if(dealer > 6) return "HIT";
                    return "STAND";
                case 14:
                    if(handP.size() == 2 && dealer == 10 && t >= 2.5 && !splitGame) {deviation = true; return "SURRENDER";}
                    if(dealer > 6) return "HIT";
                    return "STAND";
                case 13:
                    if(dealer == 2 && t <= -0.5) {deviation = true; return "HIT";}
                    if(dealer > 6) return "HIT";
                    return "STAND";
                case 12:
                    if(dealer == 2 && t >= 2.5) {deviation = true; return "STAND";}
                    if(dealer == 3 && t >= 1.5) {deviation = true; return "STAND";}
                    if(dealer <= 3) return "HIT";
                    if(dealer == 4 && t <= 0) {deviation = true; return "HIT";}
                    if(dealer > 6) return "HIT";
                    return "STAND";
                case 11:
                    if(handP.size() == 2) return "DOUBLE";
                    return "HIT";
                case 10:
                    if(handP.size() == 2 && dealer < 10) return "DOUBLE";
                    if(handP.size() == 2 && dealer == 10 && t >= 3.5) {deviation = true; return "DOUBLE";}
                    if(handP.size() == 2 && dealer == 11 && t >= 2.5) {deviation = true; return "DOUBLE";}                    
                    return "HIT";
                case 9:
                    if(handP.size() == 2 && dealer == 2 && t >= 0.5) {deviation = true; return "DOUBLE";}                    
                    if(handP.size() == 2 && dealer == 7 && t >= 2.5) {deviation = true; return "DOUBLE";}                    
                    if(handP.size() == 2 && dealer > 2 && dealer < 7) return "DOUBLE";
                    return "HIT";
                case 8:
                    if(handP.size() == 2 && dealer == 6 && t >= 1.5) {deviation = true; return "DOUBLE";}
                    return "HIT";
                default:
                    if(player > 17) return "STAND";
                    return "HIT";
            }
        }
    }

    public String dealerMoves(){
        if(dealer <= 16) return "HIT";
        if(dealer == 17 && AceD > 0) return "HIT";
        return "STAND";
    }

    public String resultSPLIT(ArrayList<Integer> hand2, int player2, boolean splitDOUBLE){ 
        int addSplitDouble = 1;
        if(splitDOUBLE) addSplitDouble = 2;
        
        if(player2 > 21) {
            sumResult+= -1*addSplitDouble;
            lossCount++;
            if(addSplitDouble == 2) dbLossCount++;
            return result() + " "+(-1*addSplitDouble);
        }
        if(player2 == dealer) {
            pushCount++;
            return result() + " 0";
        }
        if(dealer > 21){
            sumResult+= 1*addSplitDouble; 
            winCount++;
            if(addSplitDouble == 2) dbCount++;
            return result() + " "+(1*addSplitDouble);
        }

        if(player2 > dealer) {
            sumResult+= 1*addSplitDouble;
            winCount++;
            if(addSplitDouble == 2) dbCount++;
            return result() + " "+(1*addSplitDouble);
    }
        if(player2 < dealer) {
            sumResult+= -1*addSplitDouble;
            lossCount++;
            if(addSplitDouble == 2) dbLossCount++;
            return result() + " "+(-1*addSplitDouble);
        }
        
        return "SPLIT RESULT ERROR";
    }


    public String resultS(){
        sumResult-=0.5;
        lossCount++;
        sCount++;
        return "-0.5";
    }

    public String resultBJ(int hc){
        dealer += hc;
        if(player == 21 && dealer != 21){
            sumResult+=1.5;
            winCount++;
            bjCount++;
            return "1.5";
        }

        if(player != 21 && dealer == 21){
            sumResult--;
            lossCount++;
            return "-1";
        }
        
        if(player == 21 && dealer == 21){
            pushCount++;
            return "0";
        }
       return "ERROR";
    }

    public String result(){
        if(player > 21) {
            sumResult+= -1*addDouble;
            lossCount++;
            if(addDouble == 2) dbLossCount++;
            return ""+(-1*addDouble);
        }
        if(player == dealer) {
            pushCount++;
            return "0";
        }
        if(dealer > 21){
            sumResult+= 1*addDouble; 
            winCount++;
            if(addDouble == 2) dbCount++;
            return ""+(1*addDouble);
        }

        if(player > dealer) {
            sumResult+= 1*addDouble;
            winCount++;
            if(addDouble == 2) dbCount++;
            return ""+(1*addDouble);
    }
        if(player < dealer) {
            sumResult+= -1*addDouble;
            lossCount++;
            if(addDouble == 2) dbLossCount++;
            return ""+(-1*addDouble);
        }
        return "ERROR";
    }

    public String toString(){
        if(splitGame){
            return (shuffleNum + ": " + player + ": " + player2 + ": " + dealer + ": " + handP + ": " + hand2 + ": " + handD + ": " + rc + ": " + t + ": " + deviation);

        }
        
        return (shuffleNum + ": " + player + ": " + dealer + ": "+ handP + ": " + handD + ": " + rc + ": " + t + ": " + deviation);
        //return "";
        //return (t + ": " + deviation);

    }

    public String statTracker(){
        return(sumResult + ": " + winCount + ": " + bjCount + ": "  + dbCount + ": " + dbLossCount + ": " + lossCount + ": " + pushCount + ": " + sCount + ": " + splitCount + ": " + shuffleNum + ": " + gameNum);
    }

    public void reset(){
        player = 0;
        dealer = 0;
        AceD = 0;
        AceP = 0;
        handD.clear();
        handP.clear();
        deviation = false;
        addDouble = 1;
        splitGame = false;
        hand2.clear();
        player2 = 0;
    }

}
