<?php

namespace App\Controller;

use App\Form\QuestionnaireType;
use App\Service\WellnessApi;
use App\Service\WellnessApiException;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;

final class QuestionnaireController extends AbstractController
{
    #[Route('/questionnaire', name: 'app_questionnaire', methods: ['GET', 'POST'])]
    public function index(Request $request, WellnessApi $api): Response
    {
        $form = $this->createForm(QuestionnaireType::class);
        $form->handleRequest($request);

        if ($form->isSubmitted() && $form->isValid()) {
            try {
                $prediction = $api->request('POST', '/questionnaires', ['json' => $form->getData()]);
                $this->addFlash('success', 'Votre questionnaire a été analysé.');
                return $this->redirectToRoute('app_prediction_show', ['id' => $prediction['id']]);
            } catch (WellnessApiException $exception) {
                $this->addFlash('error', $exception->getMessage());
            }
        }

        return $this->render('questionnaire/index.html.twig', ['form' => $form]);
    }
}
