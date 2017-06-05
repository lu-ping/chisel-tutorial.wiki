### Introduction -- A Chisel Router
This page will take you through a very detailed, nearly line by line walk through of the implementation of a Router and of the code that tests that implementation. Along the way there will be links to further discussions on specific topics, in particular, the relation ship between what is Chisel and what is Scala.

Our Router will support three operations:
- Rout: An input packet will be routed to a specific output based on the packet header.  The output is configurable.
- Write: Sets the routing table, i.e. maps the packet header to a specific output
- Read: Allows the routing table to be read.
This router has flow control, so operations will only be performed when input is valid and receiving outputs are ready.

### Add more features
The router as it stands now does not check that its input are valid. It's possible   