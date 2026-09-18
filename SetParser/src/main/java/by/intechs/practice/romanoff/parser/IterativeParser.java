package by.intechs.practice.romanoff.parser;

import by.intechs.practice.romanoff.SetParserException;
import by.intechs.practice.romanoff.model.ElementSet;

import java.util.LinkedHashSet;

public class IterativeParser implements IParser{
    private enum TYPES{STR,NUM,IDF,SUBSET,UNKNOWN};
    @Override
    public ElementSet parse(String setString) throws SetParserException {
        TYPES currType=TYPES.UNKNOWN;
        if(setString==null||setString.isEmpty()){
            throw new SetParserException("Input is empty");
        }
        setString=setString.trim();
        if(!setString.startsWith("{")||!setString.endsWith("}")){
            throw new SetParserException("Top level set not in {}");
        }
        ElementSet result=new ElementSet(new LinkedHashSet<>());
        setString=setString.substring(1,setString.length()-1);
        // states: number,identificator,string,set
        for(int i=0;i<setString.length();i++){
            if(setString.charAt(',')==','){
                currType=TYPES.UNKNOWN;
                continue;
            }
            if(currType==TYPES.UNKNOWN&&setString.charAt(i)==' '){
                continue;
            }
            if(currType==TYPES.UNKNOWN&&(isNumber(setString.charAt(i)))){
                currType=TYPES.NUM;
            }
            if(currType==TYPES.UNKNOWN&&setString.charAt(i)=='\"'){
                currType=TYPES.STR;

            }
            if(currType==TYPES.UNKNOWN&&setString.charAt(i)=='{'){
                currType=TYPES.SUBSET;
            }
        }
        return null;
    }
    private boolean isNumber(char c){
        return c>='0'  && c<='9';
    }
    private boolean isChar(char c){
        return c>='a'  && c<='z';
    }

}
