package com.ai.pdfqa.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    private final ChatLanguageModel chatLanguageModel;
    private final EmbeddingModel embeddingModel;
    private final InMemoryEmbeddingStore<TextSegment> store;

    public DocumentService(ChatLanguageModel chatLanguageModel,
                           EmbeddingModel embeddingModel,
                           InMemoryEmbeddingStore<TextSegment> store) {
        this.chatLanguageModel = chatLanguageModel;
        this.embeddingModel = embeddingModel;
        this.store = store;
    }

    public void uploadPdf(MultipartFile file) throws IOException {
        PDDocument document = PDDocument.load(file.getInputStream());
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);
        document.close();

        List<TextSegment> segments = split(text);
        for(TextSegment segment : segments) {
            Embedding embedding = embeddingModel.embed(segment).content();
            store.add(embedding, segment);
        }
    }

    public String askQuestion(String question) {
        Embedding queryEmbedding = embeddingModel.embed(question).content();

        List<EmbeddingMatch<TextSegment>> matches = store.findRelevant(queryEmbedding, 3);
        if(matches.isEmpty()) {
            return "Answer not found";
        }

        String context =  matches.stream()
                .map(m -> m.embedded().text())
                .collect(Collectors.joining("/n/n"));
        String prompt = """
                Answer the question using ONLY the context below.
                If the answer is not in the context, say "I don't know".

                Context:
                %s

                Question:
                %s
                """.formatted(context, question);

        return chatLanguageModel.generate(prompt);
    }
    private List<TextSegment> split(String text) {
        List<TextSegment> segments = new ArrayList<>();
        int chunkSize = 800;

        for (int i = 0; i < text.length(); i += chunkSize) {
            segments.add(TextSegment.from(
                    text.substring(i, Math.min(i + chunkSize, text.length()))
            ));
        }
        return segments;
    }
}
