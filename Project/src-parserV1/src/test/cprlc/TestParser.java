package test.cprlc;

import common.ErrorHandler;
import common.FatalException;

import cprlc.IdTable;
import cprlc.Parser;
import cprlc.Scanner;

import java.io.File;
import java.io.IOException;

/**
 * Test the Parser for the CPRL programming language.
 */
public class TestParser
  {
    private static final String SUFFIX = ".cprl";

    public static void main(String[] args) throws IOException
      {
        var errorHandler = new ErrorHandler();

        try
          {
            if (args.length == 0)
              {
                printUsage();
                throw new FatalException("At least one arg required.");
              }

            for (var fileName : args)
              {
                try
                  {
                    var sourceFile = new File(fileName);

                    if (!sourceFile.isFile())
                      {
                        // see if we can find the file by appending the suffix
                        int index = fileName.lastIndexOf('.');

                        if (index < 0 || !fileName.substring(index).equals(SUFFIX))
                          {
                            fileName   += SUFFIX;
                            sourceFile  = new File(fileName);

                            if (!sourceFile.isFile())
                                throw new FatalException("File \"" + fileName + "\" not found");
                          }
                        else
                          {
                            // don't try to append the suffix
                            throw new FatalException("File \"" + fileName + "\" not found");
                          }
                      }

                    var testParser = new TestParser();
                    testParser.parse(sourceFile);
                  }
                catch (FatalException ex)
                  {
                    // report error and continue compiling
                    errorHandler.reportFatalError(ex);
                  }
              }
          }
        catch (FatalException ex)
          {
            errorHandler.reportFatalError(ex);
          }
      }

    /**
     * Parses the source file and prints error messages.
     *
     * @throws IOException if there are problems reading the source file.
     */
    public void parse(File sourceFile) throws IOException
      {
        var errorHandler = new ErrorHandler();
        var scanner = new Scanner(sourceFile, 4, errorHandler);   // 4 lookahead tokens
        var idTable = new IdTable();
        var parser  = new Parser(scanner, idTable, errorHandler);

        try (scanner)
          {
            printProgressMessage("Parsing " + sourceFile.getName() + "...");
            parser.parseProgram();

            if (errorHandler.errorsExist())
                errorHandler.printMessage("Errors detected in " + sourceFile.getName()
                                        + " -- parsing terminated.");
            else
                printProgressMessage("Parsing complete.");

          }

        System.out.println();
      }

    private static void printProgressMessage(String message)
      {
        System.out.println(message);
      }

    private static void printUsage()
      {
        System.err.println("Usage: testParser file1 file2 ...");
        System.err.println();
      }
  }
