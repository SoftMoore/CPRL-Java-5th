package test.common;

import common.ErrorHandler;
import common.FatalException;
import common.Source;

import java.io.FileReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class TestSource
  {
    public static void main(String[] args) throws IOException
      {
        var errorHandler = new ErrorHandler();

        try
          {
            if (args.length != 1)
              {
                printUsage();
                throw new FatalException("Exactly one arg required.");
              }

            var fileName = args[0];
            var reader   = new FileReader(fileName, StandardCharsets.UTF_8);
            var source   = new Source(reader);
            var out      = new PrintStream(System.out, true, StandardCharsets.UTF_8);

            try (source)
              {
                while (source.currentChar() != Source.EOF)
                  {
                    int c = source.currentChar();

                    if (c == '\n')
                        out.println("\\n\t" + source.charPosition());
                        else if (c != '\r')
                            out.println((char) c + "\t" + source.charPosition());

                     source.advance();
                  }
              }
          }
        catch (FatalException ex)
          {
            errorHandler.reportFatalError(ex);
          }
      }

    private static void printUsage()
      {
        System.err.println("Usage: testSource filename");
        System.err.println();
      }
  }
