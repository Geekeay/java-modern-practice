
static void main() {

    int[] numArr = getIntArray(10000);
    printArray(numArr);
    long startTime = logTime("Start time");

    //Selection sort
    for (int idx = 0; idx < numArr.length-1; idx++) {
        var min = numArr[idx];
        var minIdx = idx;
        var idx2 = idx + 1;
        while (idx2 < numArr.length) {
            if(min > numArr[idx2]){
                minIdx = idx2;
                min = numArr[idx2];
            }
            idx2++;
        }

        numArr[minIdx] = numArr[idx];
        numArr[idx] = min;

    }
    long endTime = logTime("End Time");
    printArray(numArr);
    System.out.println("\nTook "+(endTime-startTime)+"ms ");
}

//   8, 3, 2, 7, 4
//ONE  8 3
//     3 8
//temp
//
//TWO  3 8 2
//       2 8
//     2 3 8



static int[] getIntArray(int n){

    int[] numArr = new int[n]; //{8, 3, 2, 7, 4};
    Random rand = new Random();
    for(int idx =0; idx<n; idx++) {
        numArr[idx] = rand.nextInt(1000);
    }
    printArray(numArr);

    return numArr;
}

static int[] getIntArray(){

    int[] numArr = new int[]{8, 3, 2, 7, 4};

    return numArr;
}

static long logTime(String infoTXT){
    System.out.println("\n");
    long logTimeMS = System.currentTimeMillis();
    System.out.println(infoTXT+" : "+logTimeMS);
    return logTimeMS;
}

static void printArray(int[] numArr){
    System.out.println();
    Arrays.stream(numArr).forEach(val -> System.out.print(" "+val));
    System.out.println();
}
